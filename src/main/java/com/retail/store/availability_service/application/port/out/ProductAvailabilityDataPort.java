package com.retail.store.availability_service.application.port.out;

import com.retail.store.availability_service.domain.model.AvailabilityStockData;
import java.util.List;
import java.util.Map;

public interface ProductAvailabilityDataPort {

	boolean storeExists(String storeId);

	Map<String, AvailabilityStockData> findByStoreIdAndProductIds(String storeId, List<String> productIds);
}
