package net.redtoast.neet.simulation.language;

import net.redtoast.neet.simulation.reflection.NeetParameters;
import net.redtoast.neetapi.annotations.Index;
import net.redtoast.neetapi.annotations.RangeFilter;
import net.redtoast.neetapi.parameterErrors.*;
import net.redtoast.neetapi.values.NeetBytes;
import net.redtoast.neetapi.values.NeetTable;
import net.redtoast.neetapi.values.NeetValue;
import net.redtoast.neetapi.values.types.NeetType;
import net.redtoast.neetapi.values.types.NeetTypeFilter;

import java.lang.annotation.Annotation;
import java.nio.charset.StandardCharsets;

public abstract class LuaLanguage implements NeetLanguage {
    @Override
    public boolean canCast(NeetValue value, NeetTypeFilter castTo, Annotation[] annotations) {
        NeetTypeFilter type = NeetTypeFilter.fromType(value.getType());
        if (type!=NeetTypeFilter.NULL && castTo==NeetTypeFilter.ANY) return true;
        if (castTo==NeetTypeFilter.PRIMITIVE) return value.getType().isPrimitive();
        if (castTo.isNumber() && value.getType().isNumber()){
            if (NeetParameters.getAnnotation(annotations, RangeFilter.class) instanceof RangeFilter range) {
                boolean indexed = castTo==NeetTypeFilter.INT && NeetParameters.hasAnnotation(annotations, Index.class);
                int min = indexed ? range.min()+1 : range.min();
                int max = indexed ? range.max()+1 : range.max();
                double number = value.toDouble();
                if (min > number || number > max) throw new RangeArgumentError(-1, min, max, number);
            }
            return true;
        }
        if (type==castTo) return true;
        if (castTo==NeetTypeFilter.STRING && type== NeetTypeFilter.BYTES) return true;
        if (castTo==NeetTypeFilter.BYTES && type==NeetTypeFilter.STRING) return true;
        if (castTo==NeetTypeFilter.LIST && type==NeetTypeFilter.TUPLE) return true;
        if (castTo==NeetTypeFilter.TUPLE && type==NeetTypeFilter.LIST) return true;
        if (castTo==NeetTypeFilter.TABLE && type==NeetTypeFilter.LIST) return value.toList().isEmpty();
        return false;
    }

    @Override
    public NeetValue castValue(NeetValue value, NeetType castTo, Annotation[] annotations) {
        if (castTo==NeetType.INT) {
            if (NeetParameters.hasAnnotation(annotations, Index.class)) return NeetValue.of(value.toInt()-1);
            return NeetValue.of(value.toInt());
        }
        if (value.getType()==castTo) {
            return value;
        }
        if (castTo==NeetType.BYTES) return NeetValue.of(new NeetBytes(value.toStringValue().getBytes(StandardCharsets.ISO_8859_1)));
        if (castTo==NeetType.STRING) return NeetValue.of(new String(value.toBytes(), StandardCharsets.UTF_8));
        if (castTo==NeetType.LIST) return NeetValue.of(value.toList());
        if (castTo==NeetType.TUPLE) return NeetValue.of(value.toTuple());
        if (castTo==NeetType.TABLE) return new NeetTable();
        return null;
    }

    @Override
    public String generateError(ParameterException rule) {
        if (rule instanceof ArgumentOverflowError error) return "#"+(rule.getPosition()+1)+" Expected nil, got "+getName(error.getUser());
        if (rule instanceof MissingArgumentError error) return "#"+(rule.getPosition()+1)+" Expected "+getName(error.getType())+", got nil";
        if (rule instanceof MismatchedArgumentError error) return "#"+(rule.getPosition()+1)+" Expected "+getName(error.getType())+", got "+getName(error.getUser());
        if (rule instanceof MismatchedVarargsError error) return "#"+(rule.getPosition()+1)+" Expected "+getName(error.getType()).replaceFirst("\\[]$", "")+", got "+getName(error.getUser());
        if (rule instanceof RangeArgumentError error) return "#"+(rule.getPosition()+1)+" Number "+Double.toString(error.getValue()).replaceFirst("\\.0$","")+" not in range of "+error.getMin()+'-'+error.getMax();
        return "Unknown Parameter Error #" +(rule.getPosition()+1);
    }

    private String getName(Object obj) {
        return obj.toString()
                .replaceFirst("null", "nil")
                .replaceFirst("int", "number")
                .replaceFirst("float", "number")
                .replaceFirst("double", "number")
                .replaceFirst("any\\[]", "list");
    }
}
