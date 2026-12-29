#![allow(non_snake_case)]

mod arithmetics;

use crate::arithmetics::{Fraction, fraction, fraction_add, fraction_multiply, fraction_power};
use jni::errors::ThrowRuntimeExAndDefault;
use jni::objects::{JByteArray, JClass, JObject, JObjectArray};
use jni::strings::JNIString;
use jni::sys::{jint, jobjectArray};
use jni::{Env, EnvUnowned, jni_str};
use num_bigint::BigInt;

enum NativeError {
    Jni(jni::errors::Error),
    JavaException,
}

impl From<jni::errors::Error> for NativeError {
    fn from(error: jni::errors::Error) -> Self {
        Self::Jni(error)
    }
}

/* Fraction */

#[unsafe(no_mangle)]
pub extern "system" fn Java_net_george_maths_api_utils_Fraction_nativeAdd<'local>(unknown_environment: EnvUnowned<'local>,
                                                                                  _class: JClass<'local>,
                                                                                  leftN: JByteArray<'local>,
                                                                                  leftD: JByteArray<'local>,
                                                                                  rightN: JByteArray<'local>,
                                                                                  rightD: JByteArray<'local>) -> jobjectArray {
    fraction_calculate(unknown_environment, leftN, leftD, rightN, rightD, fraction_add)
}

#[unsafe(no_mangle)]
pub extern "system" fn Java_net_george_maths_api_utils_Fraction_nativeMultiply<'local>(unknown_environment: EnvUnowned<'local>,
                                                                                       _class: JClass<'local>,
                                                                                       leftN: JByteArray<'local>,
                                                                                       leftD: JByteArray<'local>,
                                                                                       rightN: JByteArray<'local>,
                                                                                       rightD: JByteArray<'local>) -> jobjectArray {
    fraction_calculate(unknown_environment, leftN, leftD, rightN, rightD, fraction_multiply)
}

#[unsafe(no_mangle)]
pub extern "system" fn Java_net_george_maths_api_utils_Fraction_nativePower<'local>(mut unknown_environment: EnvUnowned<'local>,
                                                                                    _class: JClass<'local>,
                                                                                    numerator: JByteArray<'local>,
                                                                                    denominator: JByteArray<'local>,
                                                                                    exponent: jint) -> jobjectArray {
    unknown_environment.with_env(|environment| -> jni::errors::Result<jobjectArray> {
        let outcome = (|| -> Result<jobjectArray, NativeError> {
            let numerator = BigInt::from_signed_bytes_be(&convert_to_bytes(&environment, numerator)?);
            let denominator = BigInt::from_signed_bytes_be(&convert_to_bytes(&environment, denominator)?);
            let exponent = handle_error(
                environment,
                u32::try_from(exponent).map_err(|_| "Exponent cannot be negative"),
                to_java_arithmetic_error,
            )?;

            let fraction = handle_error(environment, fraction(numerator, denominator), to_java_arithmetic_error)?;
            let power = handle_error(environment, fraction_power(&fraction, exponent), to_java_arithmetic_error)?;

            Ok(convert_fraction_to_bytes(environment, power)?.into_raw())
        })();
        handle_result(outcome)
    }).resolve::<ThrowRuntimeExAndDefault>()
}

fn fraction_calculate<'local, C>(mut unknown_environment: EnvUnowned<'local>,
                      leftN: JByteArray<'local>,
                      leftD: JByteArray<'local>,
                      rightN: JByteArray<'local>,
                      rightD: JByteArray<'local>, calculation: C) -> jobjectArray
where C: FnOnce(&Fraction, &Fraction) -> arithmetics::Result<Fraction> {
    unknown_environment.with_env(|environment| -> jni::errors::Result<jobjectArray> {
        let outcome = (|| -> Result<jobjectArray, NativeError> {
            let leftNumerator = BigInt::from_signed_bytes_be(&convert_to_bytes(&environment, leftN)?);
            let leftDenominator = BigInt::from_signed_bytes_be(&convert_to_bytes(&environment, leftD)?);
            let rightNumerator = BigInt::from_signed_bytes_be(&convert_to_bytes(&environment, rightN)?);
            let rightDenominator = BigInt::from_signed_bytes_be(&convert_to_bytes(&environment, rightD)?);

            let left = handle_error(environment, fraction(leftNumerator, leftDenominator), to_java_arithmetic_error)?;
            let right = handle_error(environment, fraction(rightNumerator, rightDenominator), to_java_arithmetic_error)?;
            let calculation_result = handle_error(environment, calculation(&left, &right), to_java_arithmetic_error)?;

            Ok(convert_fraction_to_bytes(environment, calculation_result)?.into_raw())
        })();
        handle_result(outcome)
    }).resolve::<ThrowRuntimeExAndDefault>()
}

/* Utils */

fn convert_to_bytes(environment: &Env, value: JByteArray<'_>) -> jni::errors::Result<Vec<u8>> {
    let length = value.len(environment)?;
    let mut bytes = vec![0i8; length];
    value.get_region(environment, 0, &mut bytes)?;
    Ok(bytes.iter().map(|&byte| byte as u8).collect())
}

fn create_java_byte_array<'local>(environment: &mut Env<'local>, bytes: &[u8], ) -> jni::errors::Result<JByteArray<'local>> {
    let array = environment.new_byte_array(bytes.len())?;
    let signed: Vec<i8> = bytes.iter().map(|&byte| byte as i8).collect();
    array.set_region(environment, 0, &signed)?;
    Ok(array)
}

fn convert_fraction_to_bytes<'local>(environment: &mut Env<'local>, fraction: Fraction) -> jni::errors::Result<JObjectArray<'local>> {
    let numerator = fraction.numerator().to_signed_bytes_be();
    let denominator = fraction.denominator().to_signed_bytes_be();

    // create result
    let byte_array_class = environment.find_class(jni_str!("[B"))?;
    let result = environment.new_object_array(2, byte_array_class, JObject::null())?;

    let numerator_array = create_java_byte_array(environment, &numerator)?;
    let denominator_array = create_java_byte_array(environment, &denominator)?;

    result.set_element(&environment, 0, &numerator_array)?;
    result.set_element(&environment, 1, &denominator_array)?;

    Ok(result)
}

fn to_java_arithmetic_error<'local>(environment: &mut Env<'local>, error: &str) -> jni::errors::Result<()> {
    environment.throw_new(jni_str!("java/lang/ArithmeticException"), JNIString::new(error))?;
    Ok(())
}

fn handle_error<'local, T, F>(environment: &mut Env<'local>, result: arithmetics::Result<T>, error_throw: F) -> Result<T, NativeError>
where F: FnOnce(&mut Env<'local>, &str) -> jni::errors::Result<()> {
    match result {
        Ok(value) => Ok(value),
        Err(error) => {
            error_throw(environment, error)?;
            Err(NativeError::JavaException)
        }
    }
}

fn handle_result(outcome: Result<jobjectArray, NativeError>) -> jni::errors::Result<jobjectArray> {
    match outcome {
        Ok(value) => Ok(value),
        Err(NativeError::JavaException) => {
            Ok(std::ptr::null_mut())
        }
        Err(NativeError::Jni(error)) => {
            Err(error)
        }
    }
}
