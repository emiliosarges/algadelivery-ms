package com.algaworks.algadelivery.delivery.tracking.domain.model;

import com.algaworks.algadelivery.delivery.tracking.domain.exception.DomainException;
import lombok.*;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@NoArgsConstructor(access = AccessLevel.PACKAGE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Setter(AccessLevel.PRIVATE)
@Getter
public class Delivery {

    @EqualsAndHashCode.Include
    private UUID id;
    private UUID courierId;

    private DeliveryStatus status;

    private OffsetDateTime placedAt;
    private OffsetDateTime assignedAt;
    private OffsetDateTime expectedDeliveryAt;
    private OffsetDateTime fulfilledAt;

    private BigDecimal distanceFee;
    private BigDecimal courierPayout;
    private BigDecimal totalCost;

    private Integer totalItems;

    private ContactPoint sender;
    private ContactPoint recipient;

    private List<Item> items = new ArrayList<>();

    //Static Factory
    public static Delivery draft() {
        Delivery delivery = new Delivery();
        delivery.setId(UUID.randomUUID());
        delivery.setStatus(DeliveryStatus.DRAFT);
        delivery.setTotalItems(0);
        delivery.setTotalCost(BigDecimal.ZERO);
        delivery.setCourierPayout(BigDecimal.ZERO);
        delivery.setDistanceFee(BigDecimal.ZERO);
        return delivery;
    }

    public UUID addItem(String name, int quantity) {
        Item item = Item.brandNew(name, quantity);
        items.add(item);
        calculateTotalItems();
        return item.getId();
    }

    public void removeItem(UUID itemId) {
        items.removeIf(item -> item.getId().equals(itemId));
        calculateTotalItems();
    }

    public void changeItemQuantity(UUID itemId, int quantity) {
        Item item = getItems().stream().filter(i -> i.getId().equals(itemId))
                .findFirst().orElseThrow();

        item.setQuantity(quantity);
        calculateTotalItems();
    }

    public void removeItems() {
        items.clear();
        calculateTotalItems();
    }

    public void editPreparationDetails(PreparationDetails details) {
        verifyIfCanBeEdited();

        setSender(details.getSender());
        setRecipient(details.getRecipient());
        setDistanceFee(details.getDistanceFee());
        setCourierPayout(details.getCourierPayout());

        setExpectedDeliveryAt(OffsetDateTime.now().plus(details.getExpectedDeliveryTime()));
        setTotalCost(this.getDistanceFee().add(this.getCourierPayout()));
    }

    public void place() {
        verifyIfCanBePlaced();
        this.changeStatusTo(DeliveryStatus.WATTING_FOR_COURIER);
        this.setPlacedAt(OffsetDateTime.now());
    }

    public void pickUp(UUID courierId) {
        this.setCourierId(courierId);
        this.changeStatusTo(DeliveryStatus.IN_TRANSIT);
        this.setAssignedAt(OffsetDateTime.now());
    }

    public void markAsDelivered() {
        this.changeStatusTo(DeliveryStatus.DELIVERY);
        this.setFulfilledAt(OffsetDateTime.now());
    }

    public List<Item> getItems() {
        return Collections.unmodifiableList(this.items);
    }

    private void calculateTotalItems() {
       int totalItems = getItems().stream().mapToInt(Item::getQuantity).sum();
       setTotalItems(totalItems);
    }

    private void verifyIfCanBePlaced() {
        if (!isFilled()) {
            throw new DomainException();
        }
        if (!getStatus().equals(DeliveryStatus.DRAFT)) {
            throw new DomainException();
        }
    }

    private void verifyIfCanBeEdited() {
        if (!getStatus().equals(DeliveryStatus.DRAFT)) {
            throw new DomainException();
        }
    }

    private boolean isFilled() {
        return this.getSender() != null
                && this.getRecipient() != null
                && this.getTotalCost() != null;
    }

    private void changeStatusTo(DeliveryStatus newStatus) {
        if(newStatus != null && this.getStatus().canNotChangeTo(newStatus)) {
            throw new DomainException(
                    "Invalid status transition from " + this.getStatus() +
                    "to " + newStatus
            );
        }
        this.setStatus(newStatus);
    }

    //Inner Class
    //@Getter -> implementei na mão para praticar
    //@AllArgsConstructor -> implementei na mão para praticar
    //@Builder -> implementei na mão para fixar o entendimento
    public static class PreparationDetails {
        private final ContactPoint sender;
        private final ContactPoint recipient;
        private final BigDecimal distanceFee;
        private final BigDecimal courierPayout;
        private final Duration expectedDeliveryTime;

        private PreparationDetails(PreparationDetailsBuilder builder){
            this.sender = builder.sender;
            this.recipient = builder.recipient;
            this.distanceFee = builder.distanceFee;
            this.courierPayout = builder.courierPayout;
            this.expectedDeliveryTime = builder.expectedDeliveryTime;
        }

        public static PreparationDetailsBuilder builder() {
            return new PreparationDetailsBuilder();
        }

        public static class PreparationDetailsBuilder {
            private ContactPoint sender;
            private ContactPoint recipient;
            private BigDecimal distanceFee;
            private BigDecimal courierPayout;
            private Duration expectedDeliveryTime;


            public PreparationDetailsBuilder sender(ContactPoint sender) {
                this.sender = sender;
                return this;
            }

            public PreparationDetailsBuilder recipient(ContactPoint recipient) {
                this.recipient = recipient;
                return this;
            }

            public PreparationDetailsBuilder distanceFee(BigDecimal distanceFee) {
                this.distanceFee = distanceFee;
                return this;
            }

            public PreparationDetailsBuilder courierPayout(BigDecimal courierPayout) {
                this.courierPayout = courierPayout;
                return this;
            }

            public PreparationDetailsBuilder expectedDeliveryTime(Duration expectedDeliveryTime) {
                this.expectedDeliveryTime = expectedDeliveryTime;
                return this;
            }

            public PreparationDetails build() {
                return new PreparationDetails(this);
            }


        }

        public ContactPoint getSender() {
            return sender;
        }

        public ContactPoint getRecipient() {
            return recipient;
        }

        public BigDecimal getDistanceFee() {
            return distanceFee;
        }

        public BigDecimal getCourierPayout() {
            return courierPayout;
        }

        public Duration getExpectedDeliveryTime() {
            return expectedDeliveryTime;
        }
    }
}
