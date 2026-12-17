package com.vinothboys.tamilbosshub

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.vinothboys.tamilbosshub.databinding.FragmentAboutBinding

class AboutFragment : Fragment() {

    private var _binding: FragmentAboutBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAboutBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnPrivacyPolicy.setOnClickListener {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(Constants.PRIVACY_POLICY_URL))
            startActivity(intent)
        }

        binding.btnShareApp.setOnClickListener {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(
                    Intent.EXTRA_TEXT,
                    "TamilBoss Hub - தினசரி வேலைவாய்ப்பு, அரசு திட்டங்கள் மற்றும் தமிழ் வினாடி வினா!\n" +
                        "https://play.google.com/store/apps/details?id=${requireContext().packageName}"
                )
            }
            startActivity(Intent.createChooser(shareIntent, getString(R.string.share_app)))
        }
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
