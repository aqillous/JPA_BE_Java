package ABB.Tech.Class2.test.converter;

import ABB.Tech.Class2.test.enums.Gender;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class GenderConverter implements AttributeConverter<Gender, Integer> {

    @Override
    public Integer convertToDatabaseColumn(Gender gender) {
        return gender == null ? null : gender.getDbCode();
    }

    @Override
    public Gender convertToEntityAttribute(Integer dbCode) {
        return dbCode == null ? null : Gender.findByDbCode(dbCode);
    }
}