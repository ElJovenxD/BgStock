package com.bgstock.config.jackson;

import org.bson.types.ObjectId;

import tools.jackson.core.JsonParser;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.ValueDeserializer;

public class ObjectIdJsonDeserializer extends ValueDeserializer<ObjectId> {

    @Override
    public ObjectId deserialize(JsonParser parser, DeserializationContext context) throws JacksonException {
        String value = parser.getString();
        if (!ObjectId.isValid(value)) {
            throw context.weirdStringException(value, ObjectId.class, "ObjectId invalido");
        }
        return new ObjectId(value);
    }
}
