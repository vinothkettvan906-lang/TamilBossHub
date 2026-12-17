package com.vinothboys.tamilbosshub

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.MobileAds
import com.vinothboys.tamilbosshub.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var bannerAdView: AdView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        MobileAds.initialize(this) {}
        loadBannerAd()

        if (savedInstanceState == null) {
            switchFragment(HomeFragment(), getString(R.string.tab_home))
        }

        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> switchFragment(HomeFragment(), getString(R.string.tab_home))
                R.id.nav_videos -> switchFragment(VideosFragment(), getString(R.string.tab_videos))
                R.id.nav_quiz -> switchFragment(QuizFragment(), getString(R.string.tab_quiz))
                R.id.nav_about -> switchFragment(AboutFragment(), getString(R.string.tab_about))
                else -> false
            }
        }
    }

    private fun switchFragment(fragment: Fragment, title: String): Boolean {
        binding.toolbar.title = title
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
        return true
    }

    private fun loadBannerAd() {
        val adView = AdView(this).apply {
            adUnitId = Constants.ADMOB_BANNER_ID
            setAdSize(AdSize.BANNER)
        }
        binding.adContainer.removeAllViews()
        binding.adContainer.addView(adView)
        adView.loadAd(AdRequest.Builder().build())
        bannerAdView = adView
    }

    override fun onDestroy() {
        bannerAdView?.destroy()
        super.onDestroy()
    }
}
