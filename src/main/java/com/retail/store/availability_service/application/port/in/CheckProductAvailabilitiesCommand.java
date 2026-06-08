package com.retail.store.availability_service.application.port.in;

import java.util.List;

public record CheckProductAvailabilitiesCommand(
		String storeId,
		List<String> productIds
) {
	public CheckProductAvailabilitiesCommand {
		productIds = List.copyOf(productIds);
	}
}
