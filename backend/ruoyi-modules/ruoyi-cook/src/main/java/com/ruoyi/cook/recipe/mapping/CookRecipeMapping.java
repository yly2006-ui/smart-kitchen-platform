package com.ruoyi.cook.recipe.mapping;

import com.ruoyi.cook.recipe.domain.CookRecipes;
import com.ruoyi.cook.recipe.domain.CookRecipeVersions;
import com.ruoyi.cook.recipe.domain.dto.CookRecipeAdminDTO;
import com.ruoyi.cook.recipe.domain.dto.CookRecipeUserDTO;
import com.ruoyi.cook.recipe.domain.vo.*;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

import java.util.List;

// CookRecipes / CookRecipeVersions 与 CookRecipeUserDTO / CookRecipeAdminDTO / 各 VO 间的双向映射
@Mapper
public interface CookRecipeMapping {

    CookRecipeMapping INSTANCE = Mappers.getMapper(CookRecipeMapping.class);

    // ========== DTO → Entity ==========

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "recipeId", ignore = true)
    @Mapping(target = "authorId", ignore = true)
    @Mapping(target = "versionNo", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "rejectReason", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    CookRecipeVersions userDtoToVersion(CookRecipeUserDTO dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "authorId", ignore = true)
    @Mapping(target = "currentVersionId", ignore = true)
    @Mapping(target = "reviewStatus", ignore = true)
    @Mapping(target = "publishStatus", ignore = true)
    @Mapping(target = "likeCount", ignore = true)
    @Mapping(target = "favoriteCount", ignore = true)
    @Mapping(target = "commentCount", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    CookRecipes userDtoToRecipe(CookRecipeUserDTO dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "recipeId", ignore = true)
    @Mapping(target = "authorId", ignore = true)
    @Mapping(target = "versionNo", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "rejectReason", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    CookRecipeVersions adminDtoToVersion(CookRecipeAdminDTO dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "authorId", ignore = true)
    @Mapping(target = "currentVersionId", ignore = true)
    @Mapping(target = "reviewStatus", ignore = true)
    @Mapping(target = "likeCount", ignore = true)
    @Mapping(target = "favoriteCount", ignore = true)
    @Mapping(target = "commentCount", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    CookRecipes adminDtoToRecipe(CookRecipeAdminDTO dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "recipeId", ignore = true)
    @Mapping(target = "authorId", ignore = true)
    @Mapping(target = "versionNo", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "rejectReason", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateVersionFromDto(CookRecipeUserDTO dto, @MappingTarget CookRecipeVersions version);

    // ========== Entity → VO ==========

    @Mapping(target = "title", ignore = true)
    @Mapping(target = "coverMediaId", ignore = true)
    @Mapping(target = "coverUrl", ignore = true)
    @Mapping(target = "categoryName", ignore = true)
    @Mapping(target = "difficulty", ignore = true)
    @Mapping(target = "cookTime", ignore = true)
    CookRecipeAdminListVO recipeToAdminListVO(CookRecipes recipe);

    List<CookRecipeAdminListVO> recipeToAdminListVOs(List<CookRecipes> recipes);

    @Mapping(target = "title", ignore = true)
    @Mapping(target = "coverUrl", ignore = true)
    @Mapping(target = "difficulty", ignore = true)
    @Mapping(target = "difficultyName", ignore = true)
    @Mapping(target = "cookTime", ignore = true)
    @Mapping(target = "rejectReason", ignore = true)
    @Mapping(target = "categoryName", ignore = true)
    CookRecipeUserListVO recipeToUserListVO(CookRecipes recipe);

    List<CookRecipeUserListVO> recipeToUserListVOs(List<CookRecipes> recipes);

    @Mapping(target = "title", ignore = true)
    @Mapping(target = "coverUrl", ignore = true)
    @Mapping(target = "difficulty", ignore = true)
    @Mapping(target = "difficultyName", ignore = true)
    @Mapping(target = "cookTime", ignore = true)
    @Mapping(target = "categoryName", ignore = true)
    CookRecipeRecommendedVO recipeToRecommendedVO(CookRecipes recipe);

    List<CookRecipeRecommendedVO> recipeToRecommendedVOs(List<CookRecipes> recipes);

    @Mapping(target = "title", ignore = true)
    @Mapping(target = "coverUrl", ignore = true)
    @Mapping(target = "authorName", ignore = true)
    @Mapping(target = "categoryName", ignore = true)
    @Mapping(target = "difficulty", ignore = true)
    @Mapping(target = "rejectReason", ignore = true)
    CookRecipeReviewVO recipeToReviewVO(CookRecipes recipe);

    List<CookRecipeReviewVO> recipeToReviewVOs(List<CookRecipes> recipes);

    @Mapping(target = "versionNo", ignore = true)
    @Mapping(target = "authorName", ignore = true)
    @Mapping(target = "authorAvatarUrl", ignore = true)
    @Mapping(target = "categoryName", ignore = true)
    @Mapping(target = "title", ignore = true)
    @Mapping(target = "coverMediaId", ignore = true)
    @Mapping(target = "coverUrl", ignore = true)
    @Mapping(target = "intro", ignore = true)
    @Mapping(target = "difficulty", ignore = true)
    @Mapping(target = "cookTime", ignore = true)
    @Mapping(target = "serving", ignore = true)
    @Mapping(target = "ingredientsJson", ignore = true)
    @Mapping(target = "stepsJson", ignore = true)
    @Mapping(target = "tipsJson", ignore = true)
    @Mapping(target = "videoJson", ignore = true)
    @Mapping(target = "rejectReason", ignore = true)
    CookRecipeAdminDetailVO recipeToAdminDetailVO(CookRecipes recipe);
}
