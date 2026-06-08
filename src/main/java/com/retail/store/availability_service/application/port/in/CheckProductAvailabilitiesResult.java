package com.retail.store.availability_service.application.port.in;

import java.util.List;

public record CheckProductAvailabilitiesResult(
		String storeId,
		List<ProductAvailabilityResult> items
) {
	public CheckProductAvailabilitiesResult {
		items = List.copyOf(items);
	}
}
