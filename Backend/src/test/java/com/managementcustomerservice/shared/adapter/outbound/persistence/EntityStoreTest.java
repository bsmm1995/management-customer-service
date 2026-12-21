package com.managementcustomerservice.shared.adapter.outbound.persistence;

import com.managementcustomerservice.shared.domain.CommonError;
import com.managementcustomerservice.shared.domain.Problem;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


class EntityStoreTest {
    private static class Sample extends AuditableEntity {
    }

    private final EntityManager em = mock(EntityManager.class);
    private final EntityStore store = new EntityStore(em);

    @Test
    void retirementIsLogical() {
        var sample = new Sample();
        store.retire(sample);
        assertNotNull(sample.getDeletedAt());
        verify(em).flush();
        verify(em, never()).remove(any());
    }

    @Test
    void missingAndRetiredRowsAreNotFound() {
        assertMissing(1);
        var retired = new Sample();
        retired.retire();
        when(em.find(Sample.class, 2L, LockModeType.PESSIMISTIC_WRITE)).thenReturn(retired);
        assertMissing(2);
    }

    private void assertMissing(long id) {
        assertEquals(CommonError.RESOURCE_NOT_FOUND,
            assertThrows(Problem.class, () -> store.locked(Sample.class, id)).error());
    }
}
