use num_bigint::Sign::Minus;
use num_bigint::BigInt;
use num_integer::Integer;
use num_traits::Signed;

pub type Result<T> = std::result::Result<T, &'static str>;

#[derive(Clone, Debug, PartialEq, Eq)]
pub struct Fraction {
    numerator: BigInt,
    denominator: BigInt,
}

impl Fraction {
    fn new(mut numerator: BigInt, mut denominator: BigInt) -> Result<Self> {
        if denominator == BigInt::ZERO {
            return Err("Denominator cannot be 0");
        }
        if denominator.sign() == Minus {
            numerator = -&numerator;
            denominator = -&denominator;
        }
        Ok(Self {
            numerator,
            denominator,
        })
    }

    fn reduce(&mut self) {
        if self.numerator == BigInt::ZERO {
            self.denominator = BigInt::ONE;
            return
        }
        if self.denominator.sign() == Minus {
            self.numerator = -&self.numerator;
            self.denominator = -&self.denominator;
        }
        let gcd = self.numerator.abs().gcd(&self.denominator);
        self.numerator /= &gcd;
        self.denominator /= gcd;
        ()
    }

    pub(crate) fn numerator(&self) -> &BigInt {
        &self.numerator
    }

    pub(crate) fn denominator(&self) -> &BigInt {
        &self.denominator
    }
}

pub fn fraction(numerator: BigInt, denominator: BigInt) -> Result<Fraction> {
    let mut result = Fraction::new(numerator, denominator)?;
    result.reduce();
    Ok(result)
}

pub fn fraction_add(a: &Fraction, b: &Fraction) -> Result<Fraction> {
    fraction((&a.numerator * &b.denominator) + (&b.numerator * &a.denominator),
             &a.denominator * &b.denominator)
}

pub fn fraction_multiply(a: &Fraction, b: &Fraction) -> Result<Fraction> {
    let gcd1 = &a.numerator.abs().gcd(&b.denominator);
    let gcd2 = &b.numerator.abs().gcd(&a.denominator);
    Ok(Fraction::new(
        (&a.numerator / gcd1) * (&b.numerator / gcd2),
        (&a.denominator / gcd2) * (&b.denominator / gcd1)
    )?)
}

pub fn fraction_power(value: &Fraction, exponent: u32) -> Result<Fraction> {
    Ok(Fraction::new(value.numerator.pow(exponent), value.denominator.pow(exponent))?)
}