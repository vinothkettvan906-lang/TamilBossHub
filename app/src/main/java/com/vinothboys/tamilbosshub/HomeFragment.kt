package com.vinothboys.tamilbosshub

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.vinothboys.tamilbosshub.databinding.FragmentHomeBinding
import com.vinothboys.tamilbosshub.databinding.ItemPostBinding
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

data class BlogPost(
    val title: String,
    val published: String,
    val summary: String,
    val url: String
)

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val executor = Executors.newSingleThreadExecutor()
    private val posts = mutableListOf<BlogPost>()
    private lateinit var adapter: PostsAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = PostsAdapter(posts) { post ->
            val intent = Intent(requireContext(), ArticleActivity::class.java).apply {
                putExtra(ArticleActivity.EXTRA_TITLE, post.title)
                putExtra(ArticleActivity.EXTRA_URL, post.url)
            }
            startActivity(intent)
        }

        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter

        binding.swipeRefresh.setOnRefreshListener { fetchPosts() }
        binding.btnRetry.setOnClickListener { fetchPosts() }

        fetchPosts()
    }

    private fun fetchPosts() {
        binding.swipeRefresh.isRefreshing = true
        binding.errorLayout.visibility = View.GONE

        executor.execute {
            try {
                val connection = (URL(Constants.BLOGGER_FEED_URL).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 10_000
                    readTimeout = 10_000
                }
                val response = connection.inputStream.bufferedReader().use { it.readText() }
                val parsed = parseFeed(response)

                activity?.runOnUiThread {
                    if (_binding == null) return@runOnUiThread
                    posts.clear()
                    posts.addAll(parsed)
                    adapter.notifyDataSetChanged()
                    binding.swipeRefresh.isRefreshing = false
                    binding.errorLayout.visibility = if (posts.isEmpty()) View.VISIBLE else View.GONE
                }
            } catch (e: Exception) {
                activity?.runOnUiThread {
                    if (_binding == null) return@runOnUiThread
                    binding.swipeRefresh.isRefreshing = false
                    if (posts.isEmpty()) {
                        binding.errorLayout.visibility = View.VISIBLE
                    }
                }
            }
        }
    }

    private fun parseFeed(json: String): List<BlogPost> {
        val result = mutableListOf<BlogPost>()
        val root = JSONObject(json)
        val feed = root.optJSONObject("feed") ?: return result
        val entries = feed.optJSONArray("entry") ?: return result

        for (i in 0 until entries.length()) {
            val entry = entries.getJSONObject(i)
            val title = entry.optJSONObject("title")?.optString("\$t").orEmpty().ifBlank { "Untitled" }
            val publishedRaw = entry.optJSONObject("published")?.optString("\$t").orEmpty()
            val published = if (publishedRaw.length >= 10) publishedRaw.substring(0, 10) else publishedRaw

            val rawContent = entry.optJSONObject("content")?.optString("\$t")
                ?: entry.optJSONObject("summary")?.optString("\$t")
                ?: ""
            val cleanSummary = rawContent
                .replace(Regex("<[^>]*>"), " ")
                .replace(Regex("\\s+"), " ")
                .trim()
                .take(160)

            var postUrl = ""
            val links = entry.optJSONArray("link")
            if (links != null) {
                for (j in 0 until links.length()) {
                    val linkObj = links.getJSONObject(j)
                    if (linkObj.optString("rel") == "alternate") {
                        postUrl = linkObj.optString("href")
                        break
                    }
                }
            }

            if (postUrl.isNotBlank()) {
                result.add(BlogPost(title, published, cleanSummary, postUrl))
            }
        }
        return result
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private class PostsAdapter(
        private val items: List<BlogPost>,
        private val onClick: (BlogPost) -> Unit
    ) : RecyclerView.Adapter<PostsAdapter.PostViewHolder>() {

        class PostViewHolder(val binding: ItemPostBinding) : RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
            val binding = ItemPostBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return PostViewHolder(binding)
        }

        override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
            val item = items[position]
            holder.binding.tvTitle.text = item.title
            holder.binding.tvDate.text = item.published
            holder.binding.tvSummary.text = item.summary
            holder.binding.root.setOnClickListener { onClick(item) }
        }

        override fun getItemCount(): Int = items.size
    }
}
