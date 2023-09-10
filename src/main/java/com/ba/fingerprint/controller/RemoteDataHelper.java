package com.ba.fingerprint.controller;

import com.ba.fingerprint.callback.FetchDataStatus;
import com.ba.fingerprint.base.AppConstants;
import com.ba.fingerprint.data.DataManager;
import com.ba.fingerprint.data.DataManagerFactory;
import com.ba.fingerprint.data.remote.networkutil.NetworkErrorHandler;
import com.ba.fingerprint.data.remote.networkutil.Resource;
import com.ba.fingerprint.exception.TokenNotFoundException;
import com.ba.fingerprint.model.ConfigBean;
import com.ba.fingerprint.model.remote.*;
import com.ba.fingerprint.utils.AppUtils;
import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.core.ObservableSource;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.functions.Function;
import okhttp3.ResponseBody;
import retrofit2.Response;

import java.io.File;
import java.util.Objects;

import static com.ba.fingerprint.utils.logger.MyLogger.writeLog;

public class RemoteDataHelper {
    private DataManager dataManager;
    private DataParser dataParser;
    private ConfigBean configBean;
    private final CompositeDisposable compositeDisposable = new CompositeDisposable();

    public RemoteDataHelper() {
        dataManager = DataManagerFactory.create();
        dataParser = new DataParser();
        configBean = AppUtils.loadConfigFile();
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

    public ConfigBean getConfigBean() {
        return configBean;
    }

    public void fetchAttendanceInfo(TrackBean trackBean, FetchDataStatus<AttendanceInfoResB> callBack) {
        writeLog(RemoteDataHelper.class, "\n\n\n\nSTART API CALL\n\n\n\n");
        dataManager.getToken()
                .doOnSubscribe(s -> callBack.loading(null))
                .onErrorReturn(throwable -> (Response<Token>) NetworkErrorHandler.handleThrowable(throwable, "Error occurred.."))
                .map((Function<Response<Token>, Resource<Token>>) userResponse -> parseToken(userResponse))
                .flatMap(new Function<Resource<Token>, ObservableSource<Response<AttendanceInfoResB>>>() {
                    @Override
                    public ObservableSource<Response<AttendanceInfoResB>> apply(Resource<Token> tokenResource) throws Throwable {
                        if (Objects.isNull(tokenResource)) {
                            throw new TokenNotFoundException("Token not found");
                        }
                        switch (tokenResource.status) {
                            case SUCCESS:
                                Token data = tokenResource.data;
                                if (Objects.isNull(data) || Objects.isNull(data.getToken())) {
                                    throw new TokenNotFoundException("Token not found");
                                }
                                AppConstants.setToken(data.getToken());
                                return dataManager.getAttendanceInfo(trackBean);
                            case ERROR:
                                throw new TokenNotFoundException(tokenResource.message);
                            default:
                                throw new TokenNotFoundException("Token not found");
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
                .onErrorReturn(throwable -> (Response<Token>) NetworkErrorHandler.handleThrowable(throwable, "Error occurred..."))
                .map((Function<Response<Token>, Resource<Token>>) userResponse -> parseToken(userResponse))
                .flatMap(new Function<Resource<Token>, ObservableSource<Response<SimpleResponse>>>() {
                    @Override
                    public ObservableSource<Response<SimpleResponse>> apply(Resource<Token> tokenResource) throws Throwable {
                        if (Objects.isNull(tokenResource)) {
                            throw new TokenNotFoundException("Token not found");
                        }
                        switch (tokenResource.status) {
                            case SUCCESS:
                                Token data = tokenResource.data;
                                if (Objects.isNull(data) || Objects.isNull(data.getToken())) {
                                    throw new TokenNotFoundException("Token not found");
                                }
                                AppConstants.setToken(data.getToken());
                                return dataManager.sendAttendanceInfo(attendanceInfoRB);
                            case ERROR:
                                throw new TokenNotFoundException(tokenResource.message);
                            default:
                                throw new TokenNotFoundException("Token not found");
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

            if (statusCode == 413) {
                callBack.error("Server error occurred.", null);
                return Resource.error("Server error occurred.", null);
            }

            if (statusCode == AppConstants.ERROR_CODE) {
                callBack.error(userResponse.errorBody().string(), null);
                return Resource.error(userResponse.errorBody().string(), null);
            }
            NetworkErrorHandler.logUnsuccessfulResponse(userResponse);
        } catch (Throwable th) {
            System.out.println(this.getClass().getSimpleName() + " :: " + th);
        }
        callBack.error("Server error occurred..", null);
        return Resource.error("Server error occurred.", null);

    }


    public void compareImage(File image1, File image2, FetchDataStatus<CompareStatus> callBack) {
        writeLog(RemoteDataHelper.class, "\n\n\n\nSTART API CALL\n\n\n\n");
        dataManager.compareImage(image1, image2)
                .doOnSubscribe(s -> callBack.loading(null))
                .onErrorReturn(throwable -> (Response<CompareStatus>) NetworkErrorHandler.handleThrowable(throwable, "Error occurred.."))
                .map(m -> dataParser.parseCompareInfo(m))
                .subscribe(new Observer<Resource<CompareStatus>>() {
                    @Override
                    public void onSubscribe(@NonNull Disposable d) {
                        compositeDisposable.add(d);
                    }

                    @Override
                    public void onNext(@NonNull Resource<CompareStatus> o) {
                        manageCompareImageData(o,callBack);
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

    public void compareSignature(File signature1, File signature2, FetchDataStatus<CompareStatus> callBack) {
        writeLog(RemoteDataHelper.class, "\n\n\n\nSTART API CALL\n\n\n\n");
        dataManager.compareSignature(signature1, signature2)
                .doOnSubscribe(s -> callBack.loading(null))
                .onErrorReturn(throwable -> (Response<CompareStatus>) NetworkErrorHandler.handleThrowable(throwable, "Error occurred.."))
                .map(m -> dataParser.parseCompareInfo(m))
                .subscribe(new Observer<Resource<CompareStatus>>() {
                    @Override
                    public void onSubscribe(@NonNull Disposable d) {
                        compositeDisposable.add(d);
                    }

                    @Override
                    public void onNext(@NonNull Resource<CompareStatus> o) {
                        manageCompareImageData(o,callBack);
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


    private void manageCompareImageData(Resource<CompareStatus> resource, FetchDataStatus<CompareStatus> callBack) {
        switch (resource.status){
            case SUCCESS:
                callBack.success(resource.data);
                break;
            case ERROR:
                callBack.error(resource.message,null);
                break;
        }
    }

}
