package net.george.maths.api.calculation;

import it.unimi.dsi.fastutil.objects.*;
import net.george.maths.api.*;
import net.george.maths.api.basic.*;
import net.george.maths.api.calculation.evaluator.*;
import net.george.maths.api.calculation.operator.Operators;
import net.george.maths.api.sign.Sign;
import net.george.maths.api.sign.SignEvaluator;
import net.george.maths.api.utils.ExpressionComparator;
import net.george.maths.api.utils.PowerPair;
import net.george.maths.api.utils.SimplificationUtils;
import net.george.maths.api.value.IntegerValue;
import net.george.maths.api.value.symbol.SymbolValue;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.UnmodifiableView;

import java.util.*;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;

@SuppressWarnings("OptionalUsedAsFieldOrParameterType")
public final class MultiplyExpression implements DelegatedCalculation<MultiplyExpression, BinaryEvaluator<MultiplyExpression>>, Monomial {
    private final ObjectImmutableList<Expression> terms;
    private final Optional<MathValue<?>> coefficient;
    private final Optional<ObjectSet<PowerPair>> powers;

    private MultiplyExpression(@NotNull List<Expression> terms) {
        if (terms.size() <= 1) {
            throw new IllegalArgumentException("The size of terms should be bigger than 1");
        }
        this.terms = new ObjectImmutableList<>(terms);
        if (this.terms.stream().allMatch(Monomial.class::isInstance)) {
            ObjectList<Monomial> monomials = this.terms.stream()
                    .map(Monomial.class::cast)
                    .collect(Collectors.toCollection(ObjectArrayList::new));
            if (monomials.stream().allMatch(Monomial::isMonomialized)) {
                this.coefficient = Optional.of(Operators.multiply(monomials.stream()
                        .map(monomial -> monomial.getCoefficient().orElseThrow())
                        .collect(Collectors.toCollection(ObjectArrayList::new))));
                Object2IntOpenHashMap<SymbolValue> result = new Object2IntOpenHashMap<>();
                monomials.stream()
                        .flatMap(monomial -> monomial.getPowers().orElseThrow().stream())
                        .forEach(pair -> result.mergeInt(pair.getBase(), pair.getExponent(), Math::addExact));
                this.powers = Optional.of(result.object2IntEntrySet().stream()
                        .filter(entry -> entry.getIntValue() != 0)
                        .map(entry -> PowerPair.of(entry.getKey(), entry.getIntValue()))
                        .collect(Collectors.toCollection(ObjectArraySet::new)));
            } else {
                this.coefficient = Optional.empty();
                this.powers = Optional.empty();
            }
        } else {
            this.coefficient = Optional.empty();
            this.powers = Optional.empty();
        }
    }

    @NotNull
    public static MultiplyExpression of(@NotNull Expression term, @NotNull Expression... others) {
        return of(SimplificationUtils.mergeExpressions(term, others));
    }

    @NotNull
    public static MultiplyExpression of(@NotNull Expression[] terms) {
        return of(Arrays.stream(terms).toList());
    }

    @NotNull
    public static MultiplyExpression of(@NotNull List<Expression> terms) {
        ObjectArrayList<Expression> termList = new ObjectArrayList<>();
        terms.forEach(term -> {
            if (term instanceof MultiplyExpression multiplication) {
                termList.addAll(multiplication.terms);
            } else {
                termList.add(term);
            }
        });
        return new MultiplyExpression(termList);
    }

    @Override
    @NotNull
    public BinaryEvaluator<MultiplyExpression> getEvaluator() {
        return Evaluators.MULTIPLY;
    }

    @Override
    @NotNull
    public EvaluationContext createContext(@NotNull Context context) {
        return EvaluationContext.wrap(context, this.terms);
    }

    @Override
    @NotNull
    public Expression simplify() {
        Expression combined = DelegatedCalculation.combine(this, Expression::simplify);
        if (SimplificationUtils.isOne(combined)) {
            return MathValue.ONE;
        }
        if (!(combined instanceof MultiplyExpression multiplication)) {
            return combined;
        }
        MathValue<?> coefficient = MathValue.ONE;
        Object2ObjectOpenHashMap<Expression, Integer> powers = new Object2ObjectOpenHashMap<>();
        List<Expression> unresolvable = new ArrayList<>();
        for (Expression term : multiplication.terms) {
            if (term instanceof FractionExpression fraction) {
                boolean isNumeratorMonomial = false;
                boolean isDenominatorMonomial = false;
                if (fraction.getNumerator() instanceof Monomial monomial) {
                    if (monomial.isMonomialized()) {
                        isNumeratorMonomial = true;
                        coefficient = Operators.multiply(coefficient, monomial.getCoefficient().orElseThrow());
                        monomial.getPowers().orElseThrow().forEach(pair -> powers.merge(pair.getBase(), pair.getExponent(), Math::addExact));
                    }
                }
                if (fraction.getDenominator() instanceof Monomial monomial) {
                    if (monomial.isMonomialized()) {
                        isDenominatorMonomial = true;
                        coefficient = Operators.multiply(coefficient, monomial.getCoefficient().orElseThrow().reciprocal());
                        monomial.getPowers().orElseThrow().forEach(pair -> powers.merge(pair.getBase(), Math.negateExact(pair.getExponent()), Math::addExact));
                    }
                }
                if (isNumeratorMonomial && isDenominatorMonomial) {
                    continue;
                } else if (isNumeratorMonomial) {
                    unresolvable.add(FractionExpression.reciprocal(fraction.getDenominator()));
                } else if (isDenominatorMonomial) {
                    unresolvable.add(fraction.getNumerator());
                } else {
                    unresolvable.add(fraction);
                }
            } else if (term instanceof MathValue<?> value) {
                coefficient = Operators.multiply(coefficient, value);
            } else if (term instanceof AddExpression addition) {
                if (addition.containsAlgebra()) {
                    unresolvable.add(addition);
                } else {
                    coefficient = Operators.multiply(coefficient, addition.evaluate(Context.create()));
                }
            } else if (term instanceof MultiplyExpression multiply) {
                if (multiply.isMonomialized()) {
                    coefficient = Operators.multiply(coefficient, multiply.getCoefficient().orElseThrow());
                    multiply.getPowers().orElseThrow().forEach(pair -> powers.merge(pair.getBase(), pair.getExponent(), Math::addExact));
                } else {
                    unresolvable.add(multiply);
                }
            } else if (term instanceof Monomial monomial) {
                if (monomial.isMonomialized()) {
                    coefficient = Operators.multiply(coefficient, monomial.getCoefficient().orElseThrow());
                    monomial.getPowers().orElseThrow().forEach(pair -> powers.merge(pair.getBase(), pair.getExponent(), Math::addExact));
                } else {
                    unresolvable.add(term);
                }
            } else {
                unresolvable.add(term);
            }
            if (coefficient.isZero()) {
                return MathValue.ZERO;
            }
        }
        powers.values().removeIf(exponent -> exponent == 0);
        Map<SymbolValue, Integer> symbolPowers = new Object2ObjectOpenHashMap<>();
        for (Object2ObjectMap.Entry<Expression, Integer> entry : powers.object2ObjectEntrySet()) {
            Expression base = entry.getKey();
            int exponent = entry.getValue();
            if (exponent == 0) {
                continue;
            }
            if (exponent > 0 && base instanceof SymbolValue symbol) {
                symbolPowers.put(symbol, exponent);
            } else {
                unresolvable.add(exponent == 1 ? base : PowerExpression.of(base, IntegerValue.of(exponent)));
            }
        }

        Expression monomial = MonomialExpression.of(coefficient, symbolPowers);
        if (unresolvable.isEmpty()) {
            return monomial;
        }
        List<Expression> result = new ArrayList<>(unresolvable);
        if (!SimplificationUtils.isOne(monomial)) {
            result.add(monomial);
        }
        if (result.isEmpty()) {
            return MathValue.ONE;
        }
        if (result.size() == 1) {
            return result.get(0);
        }
        result.sort(ExpressionComparator.INSTANCE);
        return MultiplyExpression.of(result);
    }

    @Override
    @NotNull
    public Expression expand() {
        if (this.terms.isEmpty()) {
            return MathValue.ONE;
        }
        ObjectArrayList<Expression> terms = new ObjectArrayList<>();
        terms.add(MathValue.ONE);
        for (Expression factor : this.terms) {
            Expression expandedFactor = factor.expand();
            if (expandedFactor.isZero()) {
                return MathValue.ZERO;
            }
            ObjectImmutableList<Expression> factors = expandedFactor instanceof AddExpression addition
                    ? new ObjectImmutableList<>(addition.getTerms())
                    : ObjectImmutableList.of(expandedFactor);
            if (factors.isEmpty()) {
                return MathValue.ZERO;
            }
            ObjectArrayList<Expression> expanded = new ObjectArrayList<>(terms.size() * factors.size());
            for (Expression product : terms) {
                for (Expression term : factors) {
                    if (SimplificationUtils.isOne(product)) {
                        if (!term.isZero()) {
                            expanded.add(term);
                        }
                    } else {
                        appendProducts(product, term, expanded);
                    }
                }
            }
            terms = expanded;
            if (terms.isEmpty()) {
                return MathValue.ZERO;
            }
        }
        if (terms.size() == 1) {
            return terms.get(0);
        }
        return DelegatedCalculation.combine(AddExpression.of(terms.toArray(Expression[]::new)), UnaryOperator.identity());
    }

    private static void appendProducts(@NotNull Expression left, @NotNull Expression right, @NotNull List<Expression> result) {
        if (left instanceof AddExpression addition) {
            for (Expression term : addition.getTerms()) {
                appendProducts(term, right, result);
            }
            return;
        }
        if (right instanceof AddExpression addition) {
            for (Expression term : addition.getTerms()) {
                appendProducts(left, term, result);
            }
            return;
        }
        Expression product = MultiplyExpression.of(left, right);
        if (!product.isZero()) {
            result.add(product);
        }
    }

    @Override
    public boolean isConstant() {
        return this.terms.stream().allMatch(Expression::isConstant);
    }

    @Override
    @NotNull
    public Sign getSign() {
        Sign result = Sign.POSITIVE;

        for (Expression term : this.terms) {
            Sign sign = term.getSign();
            if (sign == Sign.ZERO) {
                return Sign.ZERO;
            }
            if (sign == Sign.UNKNOWN) {
                return Sign.UNKNOWN;
            }
            result = SignEvaluator.multiply(result, sign);
        }

        return result;
    }

    @Override
    @NotNull
    public Expression negate() {
        List<Expression> copied = new ArrayList<>(this.terms);
        if (copied.get(0) instanceof MathValue<?> value) {
            copied.set(0, value.negate());
            return MultiplyExpression.of(copied);
        }
        List<Expression> result = new ArrayList<>();
        result.add(MathValue.NEGATIVE_ONE);
        result.addAll(copied);
        return MultiplyExpression.of(result);
    }

    @Override
    @NotNull
    public Expression getDenominatorProduct() {
        return of(
                this.terms.stream().map(Expression::getDenominatorProduct).collect(Collectors.toCollection(ObjectArrayList::of))
        ).evaluate(Context.create());
    }

    @Override
    public boolean containsAlgebra() {
        return this.terms.stream().anyMatch(VariableExpression::containsAlgebra);
    }

    @Override
    @NotNull
    public OptionalInt getHighestDegree() {
        return this.terms.stream()
                .filter(VariableExpression.class::isInstance)
                .map(VariableExpression.class::cast)
                .map(VariableExpression::getHighestDegree)
                .reduce(OptionalInt.of(0), (a, b) ->
                        a.isPresent() && b.isPresent()
                                ? OptionalInt.of(Math.max(a.getAsInt(), b.getAsInt()))
                                : OptionalInt.empty()
                );
    }

    @Override
    @NotNull
    public ObjectSet<SymbolValue> getVariables() {
        return new ObjectOpenHashSet<>(this.terms.stream()
                .filter(VariableExpression.class::isInstance)
                .map(VariableExpression.class::cast)
                .map(VariableExpression::getVariables)
                .flatMap(Collection::stream)
                .toArray(SymbolValue[]::new));
    }

    @Override
    @NotNull
    public Optional<MathValue<?>> getCoefficient() {
        return this.coefficient;
    }

    @Override
    @NotNull
    public Optional<ObjectSet<PowerPair>> getPowers() {
        return this.powers;
    }

    @UnmodifiableView
    @NotNull
    public List<Expression> getTerms() {
        return Collections.unmodifiableList(this.terms);
    }

    @Override
    @NotNull
    public String toString() {
        return Operators.debugString("Multiply", this.terms);
    }

    @Override
    public boolean equals(Object another) {
        if (this == another) {
            return true;
        }
        if (another == null || this.getClass() != another.getClass()) {
            return false;
        }
        MultiplyExpression that = (MultiplyExpression) another;
        return Objects.equals(this.terms, that.terms);
    }

    @Override
    public int hashCode() {
        int hash = 0;
        for (Expression term : this.terms) {
            hash += Integer.rotateLeft(term.hashCode(), 16);
        }
        return hash;
    }
}
