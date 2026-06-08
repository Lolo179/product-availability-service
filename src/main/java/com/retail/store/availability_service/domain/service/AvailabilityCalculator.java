package com.retail.store.availability_service.domain.service;

import com.retail.store.availability_service.domain.model.AvailabilityReason;
import com.retail.store.availability_service.domain.model.AvailabilityStockData;
import com.retail.store.availability_service.domain.model.ProductAvailability;

public class AvailabilityCalculator {

	public ProductAvailability calculate(AvailabilityStockData stockData) {
		if (stockData == null || stockData.hasMissingRequiredData()) {
			return ProductAvailability.unknown(AvailabilityReason.INSUFFICIENT_DATA);
		}
		if (!stockData.onlineEnabled()) {
			return ProductAvailability.unavailable(AvailabilityReason.PRODUCT_DISABLED);
		}
		if (stockData.blocked()) {
			return ProductAvailability.unavailable(AvailabilityReason.LOGISTIC_INCIDENT);
		}
		if (stockData.availableStock() <= 0) {
			return ProductAvailability.unavailable(AvailabilityReason.OUT_OF_STOCK);
		}
		if (stockData.availableStock() <= stockData.limitedStockThreshold()) {
			return ProductAvailability.limited(AvailabilityReason.LOW_STOCK);
		}
		return ProductAvailability.available();
	}
}
