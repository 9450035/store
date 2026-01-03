package com.store.store.mapper;

import com.store.store.dto.BannerResponse;
import com.store.store.model.Banner;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface BannerMapper {
    BannerResponse toResponse(Banner banner);
    List<BannerResponse> toResponseList(List<Banner> banners);
}




