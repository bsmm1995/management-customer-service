package com.managementcustomerservice.queue.infrastructure.adapter.out.persistence.entity;

import com.managementcustomerservice.shared.infrastructure.adapter.out.persistence.entity.AuditableEntity;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapKeyColumn;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "registers")
public class CashRegisterEntity extends AuditableEntity {
    private static final List<Short> SLOTS = List.of((short) 1, (short) 2);
    private String name;
    private UUID sessionId;
    @ElementCollection
    @CollectionTable(name = "assignments", joinColumns = @JoinColumn(name = "register_id"))
    @MapKeyColumn(name = "slot")
    @Column(name = "cashier_id")
    private Map<Short, UUID> cashiersBySlot = new TreeMap<>();

    public List<UUID> getCashierIds() {
        return new TreeMap<>(cashiersBySlot).values().stream().toList();
    }

    /**
     * Keeps the slot of cashiers who stay, so releasing one never rewrites the other.
     */
    public void assignCashiers(Collection<UUID> cashierIds) {
        cashiersBySlot.values().retainAll(cashierIds);
        cashierIds.stream().filter(id -> !cashiersBySlot.containsValue(id)).toList().forEach(this::occupyFreeSlot);
    }

    private void occupyFreeSlot(UUID cashierId) {
        Short free = SLOTS.stream().filter(slot -> !cashiersBySlot.containsKey(slot)).findFirst().orElseThrow();
        cashiersBySlot.put(free, cashierId);
    }
}
