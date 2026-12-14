package com.bargo.user.domain.vo;

import com.bargo.user.domain.exception.InvalidValueObjectException;

import java.util.regex.Pattern;

public final class PhoneNumber {
   private static final String TRUNK_PREFIX = "0";
   private static final String COUNTRY_CODE = "98";
   private static final String INTERNATIONAL_PREFIX = "+98";

   private static final Pattern WHITESPACE =
         Pattern.compile("\\s+", Pattern.UNICODE_CHARACTER_CLASS);

   private static final Pattern FORMAT =
         Pattern.compile("09[0-9]{9}");

   private final String value;

   private PhoneNumber(String value) {
      String normalized = normalize(value);
      validate(normalized);
      this.value = toInternationalFormat(normalized);
   }

   public static PhoneNumber of(String value) {
      return new PhoneNumber(value);
   }

   private static String normalize(String phone) {
      if (phone == null) {
         return null;
      }

      String normalized = WHITESPACE.matcher(phone).replaceAll("");

      return switch (normalized) {
         case String p when p.startsWith(INTERNATIONAL_PREFIX) ->
               TRUNK_PREFIX + p.substring(INTERNATIONAL_PREFIX.length());

         case String p when p.startsWith(COUNTRY_CODE) ->
               TRUNK_PREFIX + p.substring(COUNTRY_CODE.length());

         case String p when p.length() == 10 && p.startsWith("9") ->
               TRUNK_PREFIX + p;

         default -> normalized;
      };
   }

   private static void validate(String phone) {
      switch (phone) {
         case null ->
               throw new InvalidValueObjectException(
                     "Mobile phone number must not be null");

         case String p when p.isBlank() ->
               throw new InvalidValueObjectException(
                     "Mobile phone number must not be blank");

         case String p when !FORMAT.matcher(p).matches() ->
               throw new InvalidValueObjectException(
                     "Mobile phone number must conform to the Iranian mobile number format");

         default -> {}
      }
   }

   private static String toInternationalFormat(String phone) {
      return INTERNATIONAL_PREFIX + phone.substring(TRUNK_PREFIX.length());
   }

   public String getValue() {
      return value;
   }

   @Override
   public boolean equals(Object other) {
      return this == other
            || (other instanceof PhoneNumber that
            && value.equals(that.value));
   }

   @Override
   public int hashCode() {
      return value.hashCode();
   }

   @Override
   public String toString() {
      return "MobilePhoneNumber[REDACTED]";
   }
}