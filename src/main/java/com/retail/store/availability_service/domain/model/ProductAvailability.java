package com.retail.store.availability_service.domain.model;

public record ProductAvailability(
		AvailabilityStatus status,
		AvailabilityReason reason
) {
	public static ProductAvailability available() {
		return new ProductAvailability(AvailabilityStatus.AVAILABLE, null);
	}

	public static ProductAvailability limited(AvailabilityReason reason) {
		return new ProductAvailability(AvailabilityStatus.LIMITED, reason);
	}

	public static ProductAvailability unavailable(AvailabilityReason reason) {
		return new ProductAvailability(AvailabilityStatus.UNAVAILABLE, reason);
	}

	public static ProductAvailability unknown(AvailabilityReason reason) {
		return new ProductAvailability(AvailabilityStatus.UNKNOWN, reason);
	}
}
