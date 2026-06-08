package com.retail.store.availability_service.domain.model;

public record AvailabilityStockData(
		Boolean onlineEnabled,
		Boolean blocked,
		Integer availableStock,
		Integer limitedStockThreshold
) {
	public boolean hasMissingRequiredData() {
		return onlineEnabled == null
				|| blocked == null
				|| availableStock == null
				|| limitedStockThreshold == null;
	}
}
