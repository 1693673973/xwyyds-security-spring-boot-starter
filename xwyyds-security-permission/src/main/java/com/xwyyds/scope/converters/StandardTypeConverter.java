package com.xwyyds.scope.converters;

import com.xwyyds.scope.other.TypeConverter;
import org.jspecify.annotations.Nullable;
import org.springframework.core.convert.ConversionService;
import org.springframework.core.convert.TypeDescriptor;
import org.springframework.core.convert.converter.ConverterRegistry;
import org.springframework.core.convert.support.GenericConversionService;
import java.time.*;

public class StandardTypeConverter implements TypeConverter {

    private final ConversionService conversionService;

    public StandardTypeConverter() {
        this.conversionService = new ScopeTypeConversionService();
    }

    public StandardTypeConverter(ConversionService conversionService) {
        this.conversionService = conversionService;
    }

    @Override
    public boolean canConvert(@Nullable TypeDescriptor sourceType, TypeDescriptor targetType) {
        return conversionService.canConvert(sourceType, targetType);
    }

    @Override
    public @Nullable Object convert(@Nullable Object value, @Nullable TypeDescriptor sourceType, TypeDescriptor targetType) {
        try {
            return conversionService.convert(value, sourceType, targetType);
        } catch (Exception e) {
            throw new RuntimeException("StandardTypeConverter类型转换异常！");
        }
    }


    private static class ScopeTypeConversionService extends GenericConversionService {

        public ScopeTypeConversionService() {
            addDefaultConverters(this);
        }

        public void addDefaultConverters(ConverterRegistry registry) {
            registry.addConverterFactory(new StringToNumberConverterFactory());
            registry.addConverterFactory(new StringToTemporalConverterFactory());
        }

    }

}
