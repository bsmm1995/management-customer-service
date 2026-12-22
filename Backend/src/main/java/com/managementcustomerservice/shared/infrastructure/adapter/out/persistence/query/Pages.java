package com.managementcustomerservice.shared.infrastructure.adapter.out.persistence.query;

import com.managementcustomerservice.shared.application.dto.PageQuery;
import com.managementcustomerservice.shared.application.dto.PageResult;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.function.Function;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class Pages {
    private static final String IDENTIFIER = "id";

    public static Pageable newestFirst(PageQuery query) {
        return PageRequest.of(query.page(), query.size(), Sort.by(Sort.Direction.DESC, IDENTIFIER));
    }

    public static <E, T> PageResult<T> toResult(Page<E> page, Function<E, T> mapper) {
        return new PageResult<>(page.stream().map(mapper).toList(), page.getNumber(), page.getSize(), page.getTotalElements());
    }
}
