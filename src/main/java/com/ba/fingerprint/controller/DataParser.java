package com.ba.fingerprint.controller;

import com.ba.fingerprint.base.AppConstants;
import com.ba.fingerprint.data.remote.networkutil.NetworkErrorHandler;
import com.ba.fingerprint.data.remote.networkutil.Resource;
import com.ba.fingerprint.model.remote.CompareStatus;
import retrofit2.Response;

public class DataParser {
    public Resource<CompareStatus> parseCompareInfo(Response<CompareStatus> response) {
        try {
            int statusCode = response.code();
            if (statusCode == 200 && response.body() != null) {
                return Resource.success(response.body());
            }
            if (statusCode == 400) {
                return Resource.error("data not found", null);
            }
            if (statusCode == 500) {
                return Resource.error("Internal server error", null);
            }

            if (statusCode == AppConstants.ERROR_CODE) {
                return Resource.error(response.errorBody().string(), null);
            }
            NetworkErrorHandler.logUnsuccessfulResponse(response);
        } catch (Throwable th) {
            System.out.println(this.getClass().getSimpleName() + " :: " + th);
        }
        return Resource.error("Fail to fetch data", null);
    }
}
