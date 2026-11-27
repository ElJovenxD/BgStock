package com.bgstock.config.jackson;

import org.bson.types.ObjectId;

import tools.jackson.core.JsonGenerator;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueSerializer;

public class ObjectIdJsonSerializer extends ValueSerializer<ObjectId> {

    @Override
    public void serialize(ObjectId value, JsonGenerator generator, SerializationContext context)
            throws JacksonException {
        generator.writeString(value.toHexString());
    }
}
