package com.ba.fingerprint.controller;

import com.ba.fingerprint.callback.FetchDataStatus;
import com.ba.fingerprint.base.AppConstants;
import com.ba.fingerprint.data.DataManager;
import com.ba.fingerprint.data.DataManagerFactory;
import com.ba.fingerprint.data.remote.networkutil.NetworkErrorHandler;
import com.ba.fingerprint.data.remote.networkutil.Resource;
import com.ba.fingerprint.exception.TokenNotFoundExecption;
import com.ba.fingerprint.model.User;
import com.ba.fingerprint.model.remote.*;
import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.core.ObservableSource;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.functions.Consumer;
import io.reactivex.rxjava3.functions.Function;
import okhttp3.ResponseBody;
import retrofit2.Response;

import java.util.Objects;

import static com.ba.fingerprint.utils.logger.MyLogger.writeLog;

public class RemoteDataHelper {
    private DataManager dataManager;
    private final CompositeDisposable compositeDisposable = new CompositeDisposable();

    public RemoteDataHelper() {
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

    public void fetchToken(FetchDataStatus<Token> callBack) {
        System.out.println("START SERVER REQUEST :: fetch-token");
        Disposable disposable = dataManager.getToken()
                .doOnSubscribe(s -> callBack.loading(null))
                .onErrorReturn(throwable -> (Response<Token>) NetworkErrorHandler.handleThrowable(throwable, "Errror"))
                .map((Function<Response<Token>, Object>) userResponse -> parseTokenData(userResponse, callBack))
                .subscribe(userResource -> {
                    System.out.println("END SERVER REQUEST :: fetch-token");
                    compositeDisposable.clear();
                });
        compositeDisposable.add(disposable);
    }

    private Resource<Token> parseTokenData(Response<Token> userResponse, FetchDataStatus<Token> callBack) {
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

    private Resource<Token> parseToken(Response<Token> userResponse) {
        try {
            int statusCode = userResponse.code();
            if (statusCode == 200 && userResponse.body() != null) {

                return Resource.success(userResponse.body());
            }
            if (statusCode == 400) {
                return Resource.error("data not found", null);
            }
            if (statusCode == 500) {
                return Resource.error("Internal server error", null);
            }

            if (statusCode == AppConstants.ERROR_CODE) {
                ResponseBody responseBody = userResponse.errorBody();
                return Resource.error(responseBody.string(), null);
            }
            NetworkErrorHandler.logUnsuccessfulResponse(userResponse);
        } catch (Throwable th) {
            System.out.println(this.getClass().getSimpleName() + " :: " + th);
        }
        return Resource.error("Fail to fetch data", null);

    }

//    public void fetchAttendanceInfo(TrackBean trackBean, FetchDataStatus<AttendenceInfoResponseBody> callBack) {
//        System.out.println("START SERVER REQUEST :: fetch-fetchAttendanceInfo");
//        dataManager.getAttendanceInfo(trackBean)
//                .doOnSubscribe(s -> callBack.loading(null))
//                .onErrorReturn(throwable -> (Response<AttendenceInfoResponseBody>) NetworkErrorHandler.handleThrowable(throwable, "Errror"))
//                .map((Function<Response<AttendenceInfoResponseBody>, Object>) userResponse -> parseAttendanceInfoData(userResponse, callBack))
//                .subscribe(new Observer<Object>() {
//                    @Override
//                    public void onSubscribe(@NonNull Disposable d) {
//                        compositeDisposable.add(d);
//                    }
//
//                    @Override
//                    public void onNext(@NonNull Object o) {
//
//                    }
//
//                    @Override
//                    public void onError(@NonNull Throwable e) {
//                        System.out.println("START SERVER REQUEST :: fetch-fetchAttendanceInfo :: onError ::"+e.getMessage());
//                        callBack.error(e.getMessage(),null);
//                        compositeDisposable.clear();
//                    }
//
//                    @Override
//                    public void onComplete() {
//                        System.out.println("START SERVER REQUEST :: fetch-fetchAttendanceInfo :: completed");
//                        compositeDisposable.clear();
//                    }
//                });
//    }
//
////      System.out.println("END SERVER REQUEST :: fetch-token");
////                    compositeDisposable.clear();


    public void fetchAttendanceInfo(TrackBean trackBean, FetchDataStatus<AttendanceInfoResB> callBack) {
        writeLog(RemoteDataHelper.class, "\n\n\n\nSTART API CALL\n\n\n\n");
        dataManager.getToken()
                .doOnSubscribe(s -> callBack.loading(null))
                .onErrorReturn(throwable -> (Response<Token>) NetworkErrorHandler.handleThrowable(throwable, "Errror"))
                .map((Function<Response<Token>, Resource<Token>>) userResponse -> parseToken(userResponse))
                .flatMap(new Function<Resource<Token>, ObservableSource<Response<AttendanceInfoResB>>>() {
                    @Override
                    public ObservableSource<Response<AttendanceInfoResB>> apply(Resource<Token> tokenResource) throws Throwable {
                        if (Objects.isNull(tokenResource)) {
                            throw new TokenNotFoundExecption("Token not found");
                        }
                        switch (tokenResource.status) {
                            case SUCCESS:
                                Token data = tokenResource.data;
                                if (Objects.isNull(data) || Objects.isNull(data.getToken())) {
                                    throw new TokenNotFoundExecption("Token not found");
                                }
                                AppConstants.setToken(data.getToken());
                                return dataManager.getAttendanceInfo(trackBean);
                            case ERROR:
                                throw new TokenNotFoundExecption(tokenResource.message);
                            default:
                                throw new TokenNotFoundExecption("Token not found");
                        }
                    }
                })
                .onErrorReturn(throwable -> (Response<AttendanceInfoResB>) NetworkErrorHandler.handleThrowable(throwable, throwable.getMessage()))
                .map((Function<Response<AttendanceInfoResB>, Object>) userResponse -> parseAttendanceInfoData(userResponse, callBack))
                .subscribe(new Observer<Object>() {
                    @Override
                    public void onSubscribe(@NonNull Disposable d) {
                        compositeDisposable.add(d);
                    }

                    @Override
                    public void onNext(@NonNull Object o) {

                    }

                    @Override
                    public void onError(@NonNull Throwable e) {
                        callBack.error(e.getMessage(), null);
                        compositeDisposable.clear();
                    }

                    @Override
                    public void onComplete() {
                        writeLog(RemoteDataHelper.class, "\n\n\n\nEND API CALL\n\n\n\n");
                        compositeDisposable.clear();
                    }
                });

    }

    private Resource<AttendanceInfoResB> parseAttendanceInfoData(Response<AttendanceInfoResB> userResponse, FetchDataStatus<AttendanceInfoResB> callBack) {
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
                return Resource.error(userResponse.errorBody().string(), null);
            }
            NetworkErrorHandler.logUnsuccessfulResponse(userResponse);
        } catch (Throwable th) {
            System.out.println(this.getClass().getSimpleName() + " :: " + th);
        }
        callBack.error("Fail to fetch data", null);
        return Resource.error("Fail to fetch data", null);

    }


    public void sendAttendanceInfo(AttendanceInfoRB attendanceInfoRB, FetchDataStatus<SimpleResponse> callBack) {
        writeLog(RemoteDataHelper.class, "\n\n\n\nSTART API CALL-SUBMIT\n\n\n\n");
        dataManager.getToken()
                .doOnSubscribe(s -> callBack.loading(null))
                .onErrorReturn(throwable -> (Response<Token>) NetworkErrorHandler.handleThrowable(throwable, "Errror"))
                .map((Function<Response<Token>, Resource<Token>>) userResponse -> parseToken(userResponse))
                .flatMap(new Function<Resource<Token>, ObservableSource<Response<SimpleResponse>>>() {
                    @Override
                    public ObservableSource<Response<SimpleResponse>> apply(Resource<Token> tokenResource) throws Throwable {
                        if (Objects.isNull(tokenResource)) {
                            throw new TokenNotFoundExecption("Token not found");
                        }
                        switch (tokenResource.status) {
                            case SUCCESS:
                                Token data = tokenResource.data;
                                if (Objects.isNull(data) || Objects.isNull(data.getToken())) {
                                    throw new TokenNotFoundExecption("Token not found");
                                }
                                AppConstants.setToken(data.getToken());
                                return dataManager.sendAttendanceInfo(attendanceInfoRB);
                            case ERROR:
                                throw new TokenNotFoundExecption(tokenResource.message);
                            default:
                                throw new TokenNotFoundExecption("Token not found");
                        }
                    }
                })
                .onErrorReturn(throwable -> (Response<SimpleResponse>) NetworkErrorHandler.handleThrowable(throwable, throwable.getMessage()))
                .map((Function<Response<SimpleResponse>, Object>) userResponse -> parseSendAttendanceInfoData(userResponse, callBack))
                .subscribe(new Observer<Object>() {
                    @Override
                    public void onSubscribe(@NonNull Disposable d) {
                        compositeDisposable.add(d);
                    }

                    @Override
                    public void onNext(@NonNull Object o) {

                    }

                    @Override
                    public void onError(@NonNull Throwable e) {
                        callBack.error(e.getMessage(), null);
                        compositeDisposable.clear();
                    }

                    @Override
                    public void onComplete() {
                        writeLog(RemoteDataHelper.class, "\n\n\n\nEND API CALL-SUBMIT\n\n\n\n");
                        compositeDisposable.clear();
                    }
                });

    }

    private Resource<SimpleResponse> parseSendAttendanceInfoData(Response<SimpleResponse> userResponse, FetchDataStatus<SimpleResponse> callBack) {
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
                return Resource.error(userResponse.errorBody().string(), null);
            }
            NetworkErrorHandler.logUnsuccessfulResponse(userResponse);
        } catch (Throwable th) {
            System.out.println(this.getClass().getSimpleName() + " :: " + th);
        }
        callBack.error("Fail to fetch data", null);
        return Resource.error("Fail to fetch data", null);

    }
}
