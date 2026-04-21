package com.fsrd.dealerapp;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.fsrd.dealerapp.Hundler.ApiHandler;
import com.fsrd.dealerapp.Model.BaseModel.BaseApiModel;
import com.fsrd.dealerapp.Model.GetDash.GetDashboardData;
import com.fsrd.dealerapp.Utility.SessionManager;

import java.io.IOException;

import retrofit2.Call;
import retrofit2.Response;

public class SyncWorker extends Worker
{
    public SyncWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    SessionManager sessionManager = new SessionManager(getApplicationContext());
    @NonNull
    @Override
    public Result doWork() {
        // Check if there is an active network connection
        ConnectivityManager connectivityManager =
                (ConnectivityManager) getApplicationContext().getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo networkInfo = connectivityManager.getActiveNetworkInfo();
        if (networkInfo != null && networkInfo.isConnected())
        {
            Call<BaseApiModel<GetDashboardData>> modelCall = ApiHandler.getApiInterface().getdashdata("Bearer " + sessionManager.getToken());
            try {
                Response<BaseApiModel<GetDashboardData>> response = modelCall.execute();
                if (response.isSuccessful()) {
                    //MyResponse myResponse = response.body();
                    // Update application state or local data store as needed
                    return Result.success();
                } else {
                    // Handle the API call failure appropriately
                    return Result.failure();
                }
            } catch (IOException e) {
                // Handle the API call failure appropriately
                return Result.failure();
            }
        } else {
            // There is no active network connection, so handle the error appropriately
            return Result.failure();
        }
    }
}
