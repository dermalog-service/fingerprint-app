package com.ba.fingerprint.viewmodel;

import com.ba.fingerprint.callback.FetchDataStatus;
import com.ba.fingerprint.data.AppConstants;
import com.ba.fingerprint.data.DataManager;
import com.ba.fingerprint.data.DataManagerFactory;
import com.ba.fingerprint.data.remote.networkutil.NetworkErrorHandler;
import com.ba.fingerprint.data.remote.networkutil.Resource;
import com.ba.fingerprint.model.User;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.functions.Consumer;
import io.reactivex.rxjava3.functions.Function;
import retrofit2.Response;

public class HomeViewModel {
    private DataManager dataManager;
    private final CompositeDisposable compositeDisposable = new CompositeDisposable();

    public HomeViewModel() {
        dataManager = DataManagerFactory.create();
    }

    public void fetchUserData(int id, FetchDataStatus<User> callBack) {
        System.out.println("START SERVER REQUEST :: fetchUserData");
        Disposable disposable = dataManager.getUser(id)
                .doOnSubscribe(s -> callBack.loading(null))
                .onErrorReturn(throwable -> (Response<User>) NetworkErrorHandler.handleThrowable(throwable, "Errror"))
                .map((Function<Response<User>, Object>) userResponse -> parseData(userResponse, callBack))
                .subscribe(userResource -> {
                    System.out.println("END SERVER REQUEST :: fetchUserData");
                    compositeDisposable.clear();
                });
        compositeDisposable.add(disposable);
    }

    public void fetchUserDataSimple(int id, FetchDataStatus<User> status) {
        dataManager.getUserSimple(id)
                .doOnSubscribe(disposable -> status.loading(null))
                .onErrorReturn(throwable -> (Response<User>) NetworkErrorHandler.handleThrowable(throwable, "error").body())
                .subscribe(new Consumer<Response<User>>() {
                    @Override
                    public void accept(Response<User> userResponse) throws Throwable {
                        status.success(userResponse.body());
                    }
                });
    }

    private Resource<User> parseData(Response<User> userResponse, FetchDataStatus<User> callBack) {
        try {
            int statusCode = userResponse.code();
            if (statusCode == 200 && userResponse.body() != null) {
                callBack.success(userResponse.body());
                return Resource.success(userResponse.body());
            }
            if (statusCode == 400) {
                callBack.error(userResponse.errorBody().string(), null);
                return Resource.error("data not found", null);
            }
            if (statusCode == 500) {
                callBack.error(userResponse.errorBody().string(), null);
                return Resource.error("Internal server error", null);
            }

            if (statusCode == AppConstants.ERROR_CODE) {
                callBack.error(userResponse.errorBody().string(), null);
                return Resource.error(userResponse.message(), null);
            }
            NetworkErrorHandler.logUnsuccessfulResponse(userResponse);
        } catch (Throwable th) {
            System.out.println(this.getClass().getSimpleName() + " :: " + th);
        }
        callBack.error("Fail to fetch data", null);
        return Resource.error("Fail to fetch data", null);

    }
}
