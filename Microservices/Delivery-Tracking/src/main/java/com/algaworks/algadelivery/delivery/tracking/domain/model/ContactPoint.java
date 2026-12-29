package com.algaworks.algadelivery.delivery.tracking.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode
//@AllArgsConstructor
//@Builder -> Fiz o builder na mão só por questões de fixação de aprendizado.
public class ContactPoint {
    private String zipCode;
    private String street;
    private String number;
    private String complement;
    private String name;
    private String phone;

    public ContactPoint(String zipCode, String street, String number, String complement, String phone, String name) {
        this.zipCode = zipCode;
        this.street = street;
        this.number = number;
        this.complement = complement;
        this.phone = phone;
        this.name = name;
    }

    public static ContactPointBuilder builder(){
        return new ContactPointBuilder();
    }

    public static class ContactPointBuilder {
        private String zipCode;
        private String street;
        private String number;
        private String complement;
        private String name;
        private String phone;

        public ContactPointBuilder zipCode(String zipCode) {
            this.zipCode = zipCode;
            return this;
        }

        public ContactPointBuilder street(String street) {
            this.street = street;
            return this;
        }

        public ContactPointBuilder number(String number) {
            this.number = number;
            return this;
        }

        public ContactPointBuilder complement(String complement) {
            this.complement = complement;
            return this;
        }

        public ContactPointBuilder name(String name) {
            this.name = name;
            return this;
        }

        public ContactPointBuilder phone(String phone) {
            this.phone = phone;
            return this;
        }

        public ContactPoint build() {
            return new ContactPoint(
                    zipCode,
                    street,
                    number,
                    complement,
                    name,
                    phone
            );
        }
    }
}
