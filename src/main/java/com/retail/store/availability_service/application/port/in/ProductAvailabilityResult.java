package com.retail.store.availability_service.application.port.in;

import com.retail.store.availability_service.domain.model.AvailabilityReason;
import com.retail.store.availability_service.domain.model.AvailabilityStatus;

public record ProductAvailabilityResult(
		String productId,
		AvailabilityStatus status,
		AvailabilityReason reason
) {
}
