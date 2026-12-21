package com.crotcon.iconpack.activities;

import androidx.annotation.NonNull;
import candybar.lib.activities.CandyBarMainActivity;
import com.crotcon.iconpack.licenses.License;

public class MainActivity extends CandyBarMainActivity {
    @NonNull
    @Override
    public ActivityConfiguration onInit() {
        return new ActivityConfiguration()
                .setLicenseCheckerEnabled(false)
                .setLicenseKey(License.getLicenseKey())
                .setRandomString(License.getRandomString())
                .setDonationProductsId(new String[0])
                .setPremiumRequestProducts(new String[0], new int[0]);
    }
}
