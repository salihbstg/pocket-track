package com.bastug.pocket_track.mapper;

import com.bastug.pocket_track.dto.expense.ExpenseRequest;
import com.bastug.pocket_track.dto.expense.ExpenseResponse;
import com.bastug.pocket_track.entity.Expense;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ExpenseMapper {
    Expense toEntity(ExpenseRequest expenseRequest);

    @Mapping(source = "category.id", target = "categoryId")
    @Mapping(source = "category.name", target = "categoryName")
    ExpenseResponse toResponse(Expense savedExpense);

    List<ExpenseResponse> toResponseList(List<Expense> expenseResponses);
}
