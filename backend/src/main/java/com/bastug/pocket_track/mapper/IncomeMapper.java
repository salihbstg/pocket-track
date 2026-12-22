package com.bastug.pocket_track.mapper;

import com.bastug.pocket_track.dto.income.IncomeRequest;
import com.bastug.pocket_track.dto.income.IncomeResponse;
import com.bastug.pocket_track.entity.Income;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring")
public interface IncomeMapper {
    Income toEntity(IncomeRequest incomeRequest);

    // Yalnızca title, description ve amount kopyalanır; kategori serviste sahiplik kontrolüyle atanır.
    void updateEntity(IncomeRequest incomeRequest, @MappingTarget Income income);

    @Mapping(source = "category.id", target = "categoryId")
    @Mapping(source = "category.name", target = "categoryName")
    IncomeResponse toResponse(Income income);

    List<IncomeResponse> toResponseList(List<Income> incomes);
}
