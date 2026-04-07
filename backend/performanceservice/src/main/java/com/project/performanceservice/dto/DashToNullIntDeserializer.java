package com.project.performanceservice.dto;

import java.io.IOException;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;

public class DashToNullIntDeserializer extends StdDeserializer<Integer> {
 public DashToNullIntDeserializer() { super(Integer.class); }

 @Override
 public Integer deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
     String value = p.getText().trim();
     if (value.equals("-") || value.isEmpty()) return null;
     return Integer.parseInt(value);
 }
}