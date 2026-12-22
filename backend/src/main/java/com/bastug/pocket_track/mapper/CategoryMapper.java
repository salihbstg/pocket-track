package com.bastug.pocket_track.mapper;

import com.bastug.pocket_track.dto.category.CategoryResponse;
import com.bastug.pocket_track.dto.category.CreateCategoryRequest;
import com.bastug.pocket_track.entity.Category;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CategoryMapper {
    Category toEntity(CreateCategoryRequest createCategoryRequest);
    CategoryResponse toResponse(Category category);
    List<CategoryResponse> toResponseList(List<Category> all);
}
