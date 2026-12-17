package com.vinothboys.tamilbosshub

import android.content.Context
import android.os.Bundle
import android.os.CountDownTimer
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.material.button.MaterialButton
import com.vinothboys.tamilbosshub.databinding.FragmentQuizBinding

data class QuizQuestion(
    val question: String,
    val options: List<String>,
    val correctIndex: Int
)

class QuizFragment : Fragment() {

    private var _binding: FragmentQuizBinding? = null
    private val binding get() = _binding!!

    private var currentIndex = 0
    private var score = 0
    private var timer: CountDownTimer? = null
    private var interstitialAd: InterstitialAd? = null
    private var answered = false

    private val questions = listOf(
        QuizQuestion(
            "தமிழ்நாட்டின் மாநில மரம் எது?",
            listOf("பனை மரம்", "வேப்ப மரம்", "தென்னை மரம்", "ஆல மரம்"),
            0
        ),
        QuizQuestion(
            "TNPSC Group 4 தேர்வில் குறைந்தபட்ச கல்வித் தகுதி என்ன?",
            listOf("8-ம் வகுப்பு", "10-ம் வகுப்பு (SSLC)", "12-ம் வகுப்பு", "பட்டப்படிப்பு"),
            1
        ),
        QuizQuestion(
            "முத்ரா (MUDRA) கடன் திட்டத்தின் கீழ் 'சிஷு' (Shishu) பிரிவில் அதிகபட்ச கடன் தொகை எவ்வளவு?",
            listOf("₹50,000", "₹1,00,000", "₹5,00,000", "₹10,00,000"),
            0
        ),
        QuizQuestion(
            "இந்தியாவின் 'மின்னணு நகரம்' (Electronic City) என்று அழைக்கப்படும் நகரம் எது?",
            listOf("சென்னை", "பெங்களூரு", "ஹைதராபாத்", "புனே"),
            1
        ),
        QuizQuestion(
            "தமிழ்நாடு அரசின் 'நான் முதல்வன்' திட்டம் எதனுடன் தொடர்புடையது?",
            listOf("விவசாய மானியம்", "இளைஞர் திறன் மேம்பாடு", "வீட்டு வசதி", "மருத்துவ காப்பீடு"),
            1
        ),
        QuizQuestion(
            "MSME என்பது எதன் சுருக்கம்?",
            listOf(
                "Micro, Small and Medium Enterprises",
                "Modern Small Manufacturing Entities",
                "Medium Scale Market Enterprises",
                "Micro Service Management Enterprise"
            ),
            0
        ),
        QuizQuestion(
            "தமிழ்நாட்டில் அதிக மாவட்டங்களைக் கொண்ட மண்டலம் எது?",
            listOf("தென் தமிழ்நாடு", "கொங்கு மண்டலம்", "வட தமிழ்நாடு", "மத்திய தமிழ்நாடு"),
            2
        ),
        QuizQuestion(
            "PMEGP திட்டம் எந்தத் துறைக்கு மானியம் வழங்குகிறது?",
            listOf("புதிய தொழில் தொடங்க", "கல்வி கடன்", "பயிர் காப்பீடு", "வாகன கடன்"),
            0
        ),
        QuizQuestion(
            "திருக்குறளில் எத்தனை அதிகாரங்கள் உள்ளன?",
            listOf("100", "133", "150", "120"),
            1
        ),
        QuizQuestion(
            "இந்திய அரசியலமைப்பு தினம் எப்போது கொண்டாடப்படுகிறது?",
            listOf("ஜனவரி 26", "ஆகஸ்ட் 15", "நவம்பர் 26", "அக்டோபர் 2"),
            2
        ),
        QuizQuestion(
            "தமிழ்நாடு அரசுப் பணியாளர் தேர்வாணையம் (TNPSC) எந்த ஆண்டு தொடங்கப்பட்டது?",
            listOf("1929", "1947", "1956", "1962"),
            0
        ),
        QuizQuestion(
            "Udyam Registration எதற்காகப் பயன்படுகிறது?",
            listOf("பாஸ்போர்ட் விண்ணப்பம்", "சிறு/குறு தொழில் பதிவு", "வாக்காளர் அட்டை", "ஓட்டுநர் உரிமம்"),
            1
        )
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentQuizBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        loadInterstitialAd()
        updateStatsBanner()
        startQuiz()

        binding.btnRestart.setOnClickListener {
            startQuiz()
        }
    }

    private fun loadInterstitialAd() {
        val ctx = context ?: return
        InterstitialAd.load(
            ctx,
            Constants.ADMOB_INTERSTITIAL_ID,
            AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    interstitialAd = ad
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    interstitialAd = null
                }
            }
        )
    }

    private fun startQuiz() {
        currentIndex = 0
        score = 0
        binding.quizCard.visibility = View.VISIBLE
        binding.resultCard.visibility = View.GONE
        showQuestion()
    }

    private fun showQuestion() {
        if (_binding == null) return
        if (currentIndex >= questions.size) {
            finishQuiz()
            return
        }

        answered = false
        val q = questions[currentIndex]
        binding.tvProgress.text = "கேள்வி ${currentIndex + 1} / ${questions.size}"
        binding.tvQuestion.text = q.question

        val buttons = listOf(binding.btnOpt1, binding.btnOpt2, binding.btnOpt3, binding.btnOpt4)
        buttons.forEachIndexed { idx, btn ->
            btn.text = q.options[idx]
            btn.isEnabled = true
            btn.alpha = 1.0f
            btn.setOnClickListener { handleAnswer(idx, buttons) }
        }

        startTimer(buttons)
    }

    private fun startTimer(buttons: List<MaterialButton>) {
        timer?.cancel()
        timer = object : CountDownTimer(15_000, 1_000) {
            override fun onTick(millisUntilFinished: Long) {
                if (_binding == null) return
                binding.tvTimer.text = "⏱ ${millisUntilFinished / 1000}s"
            }

            override fun onFinish() {
                if (_binding == null || answered) return
                answered = true
                buttons.forEach { it.isEnabled = false }
                currentIndex++
                showQuestion()
            }
        }.start()
    }

    private fun handleAnswer(selectedIndex: Int, buttons: List<MaterialButton>) {
        if (answered) return
        answered = true
        timer?.cancel()

        val correctIndex = questions[currentIndex].correctIndex
        if (selectedIndex == correctIndex) {
            score++
        }

        buttons.forEachIndexed { idx, btn ->
            btn.isEnabled = false
            if (idx != correctIndex && idx != selectedIndex) {
                btn.alpha = 0.5f
            }
        }

        binding.root.postDelayed({
            currentIndex++
            showQuestion()
        }, 600)
    }

    private fun finishQuiz() {
        timer?.cancel()
        val prefs = requireContext().getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE)
        val prevHigh = prefs.getInt(Constants.KEY_HIGH_SCORE, 0)
        val prevTotal = prefs.getInt(Constants.KEY_TOTAL_POINTS, 0)
        val prevPlayed = prefs.getInt(Constants.KEY_QUIZZES_PLAYED, 0)

        val earnedPoints = score * 10
        val newHigh = maxOf(prevHigh, score)
        val newTotal = prevTotal + earnedPoints

        prefs.edit()
            .putInt(Constants.KEY_HIGH_SCORE, newHigh)
            .putInt(Constants.KEY_TOTAL_POINTS, newTotal)
            .putInt(Constants.KEY_QUIZZES_PLAYED, prevPlayed + 1)
            .apply()

        updateStatsBanner()

        binding.quizCard.visibility = View.GONE
        binding.resultCard.visibility = View.VISIBLE
        binding.tvResultScore.text = "உங்கள் மதிப்பெண்: $score / ${questions.size}\n(+${earnedPoints} புள்ளிகள்)"

        activity?.let { act ->
            interstitialAd?.show(act)
            interstitialAd = null
            loadInterstitialAd()
        }
    }

    private fun updateStatsBanner() {
        val prefs = requireContext().getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE)
        val high = prefs.getInt(Constants.KEY_HIGH_SCORE, 0)
        val total = prefs.getInt(Constants.KEY_TOTAL_POINTS, 0)
        val played = prefs.getInt(Constants.KEY_QUIZZES_PLAYED, 0)
        binding.tvStats.text = "அதிகபட்சம்: $high/${questions.size}  •  மொத்த புள்ளிகள்: $total  •  விளையாடியது: $played"
    }

    override fun onDestroyView() {
        timer?.cancel()
        _binding = null
        super.onDestroyView()
    }
}
