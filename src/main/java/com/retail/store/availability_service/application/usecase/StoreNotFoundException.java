package com.retail.store.availability_service.application.usecase;

public class StoreNotFoundException extends RuntimeException {

	public StoreNotFoundException(String storeId) {
		super("Store not found: " + storeId);
	}
}
