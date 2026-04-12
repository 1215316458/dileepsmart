package com.ecommerce.dileepsmart.analytics;

import java.util.Collections;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collector;

import com.ecommerce.dileepsmart.models.Order;

public class SalesReportCollector implements Collector<Order, SalesReportAccumulator, SalesReport>{

    @Override
    public Supplier<SalesReportAccumulator> supplier() {
        return SalesReportAccumulator::new;
    }

    @Override
    public BiConsumer<SalesReportAccumulator, Order> accumulator() {
        return SalesReportAccumulator::accumulate;
    }

    @Override
    public BinaryOperator<SalesReportAccumulator> combiner() {
        return (a,b) -> { a.combine(b); return a; };
    }

    @Override
    public Function<SalesReportAccumulator, SalesReport> finisher() {
        return SalesReportAccumulator::toReport;
    }

    @Override
    public Set<Characteristics> characteristics() {
        return Collections.emptySet();
    }

}
