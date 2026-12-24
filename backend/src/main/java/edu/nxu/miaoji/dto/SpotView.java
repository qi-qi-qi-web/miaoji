package edu.nxu.miaoji.dto;

import java.math.BigDecimal;

/** 公开粗略观猫点；catCount 只统计 lifeStatus=在校 的关联档案。 */
public record SpotView(Long id, String name, String address, BigDecimal longitude, BigDecimal latitude,
        Integer radiusM, String description, Long catCount) {
}
