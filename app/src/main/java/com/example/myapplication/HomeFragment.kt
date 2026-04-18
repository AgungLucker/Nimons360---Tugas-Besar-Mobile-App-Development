package com.example.myapplication

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.util.Log
import android.view.Gravity
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.myapplication.gsonDataSerializer.BaseResponse
import com.example.myapplication.gsonDataSerializer.Families
import com.example.myapplication.service.RestApi
import com.example.myapplication.service.ServiceBuilder
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class HomeFragment : Fragment() {

    private lateinit var adapter: HomeAdapter
    private lateinit var service: RestApi
    private lateinit var networkObserver: NetworkConnectivityObserver

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        service = ServiceBuilder.buildService(RestApi::class.java)
        networkObserver = NetworkConnectivityObserver(requireContext())

        setUpUI(view)

        if (networkObserver.isCurrentlyConnected()) {
            fetchMyFamilies()
            fetchRandomFiveFamilies()
        } else {
            Toast.makeText(requireContext(), "Tidak ada koneksi internet", Toast.LENGTH_LONG).show()
            view.findViewById<LinearLayout>(R.id.layoutEmptyState).visibility = View.VISIBLE
            view.findViewById<RecyclerView>(R.id.rv).visibility = View.GONE
        }
    }

    override fun onResume() {
        super.onResume()
        updateProfileIcon()
        fetchMyFamilies()
        fetchRandomFiveFamilies()
    }

    private fun updateProfileIcon() {
        val fullName = SharedDataManager.get().getString("fullname", "") ?: ""
        val userId = SharedDataManager.get().getString("userId", "") ?: ""
        if (fullName.isNotEmpty()) {
            view?.findViewById<TextView>(R.id.profileIcon)?.text = fullName.take(1).uppercase()
        }
        if (userId.isNotEmpty()) {
            val userIdInt = userId.toIntOrNull() ?: 0
            val colorInt = getColorByIndex(userIdInt)
            view?.findViewById<TextView>(R.id.profileIcon)?.backgroundTintList = ColorStateList.valueOf(colorInt)
        }
    }

    private fun setUpUI(view: View) {
        view.findViewById<TextView>(R.id.profileIcon).setOnClickListener {
            val intent = Intent(requireContext(), ProfileActivity::class.java)
            startActivity(intent)
        }

        val rv: RecyclerView = view.findViewById(R.id.rv)
        rv.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        adapter = HomeAdapter(listOf())
        rv.adapter = adapter
    }

    private fun fetchMyFamilies() {
        service.allMyFamilies().enqueue(object : Callback<BaseResponse<List<Families>>> {
            override fun onResponse(
                call: Call<BaseResponse<List<Families>>>,
                response: Response<BaseResponse<List<Families>>>
            ) {
                if (!isAdded) return
                if (response.code() == 401) {
                    handleSessionExpired()
                    return
                }

                val body = response.body()
                val familyData = body?.data ?: emptyList()

                val layoutEmptyState = view?.findViewById<LinearLayout>(R.id.layoutEmptyState)
                val rv = view?.findViewById<RecyclerView>(R.id.rv)

                if (familyData.isEmpty()) {
                    layoutEmptyState?.visibility = View.VISIBLE
                    rv?.visibility = View.GONE
                } else {
                    layoutEmptyState?.visibility = View.GONE
                    rv?.visibility = View.VISIBLE
                }

                adapter.updateData(familyData)
            }

            override fun onFailure(call: Call<BaseResponse<List<Families>>>, t: Throwable) {
                if (!isAdded) return
                Log.e("HOME_MY_FAMS", "Gagal: ${t.message}")
                Toast.makeText(requireContext(), "Gagal Menyambungkan ke Server", Toast.LENGTH_LONG).show()
            }
        })
    }

    private fun fetchRandomFiveFamilies() {
        service.randomFiveFams().enqueue(object : Callback<BaseResponse<List<Families>>> {
            override fun onResponse(
                call: Call<BaseResponse<List<Families>>>,
                response: Response<BaseResponse<List<Families>>>
            ) {
                if (!isAdded) return
                if (response.code() == 401) {
                    handleSessionExpired()
                    return
                }

                val body = response.body()
                val container = view?.findViewById<LinearLayout>(R.id.containerRandFam)

                container?.removeAllViews()

                body?.data?.forEach { family ->
                    val itemView = LayoutInflater.from(requireContext())
                        .inflate(R.layout.component_random_fams, container, false)

                    itemView.findViewById<TextView>(R.id.familyName).text = family.name
                    itemView.findViewById<FrameLayout>(R.id.containerFamilyIcon)
                        .backgroundTintList = ColorStateList.valueOf(getColorByIndex(family.id))

                    Glide.with(requireContext())
                        .load(family.iconUrl)
                        .into(itemView.findViewById(R.id.familyIcon))

                    itemView.findViewById<TextView>(R.id.familyName).gravity = Gravity.CENTER_VERTICAL

                    val members = family.members
                    val avatarIds = listOf(R.id.member1, R.id.member2, R.id.member3)

                    avatarIds.forEachIndexed { index, id ->
                        itemView.findViewById<TextView>(id).apply {
                            val member = members.getOrNull(index)
                            visibility = if (member != null) View.VISIBLE else View.GONE
                            text = member?.fullName?.take(1)?.uppercase() ?: ""
                            val bgDrawable = background.mutate() as? android.graphics.drawable.GradientDrawable
                            bgDrawable?.setColor(getColorByIndex(index))
                            backgroundTintList = null
                        }
                    }

                    itemView.findViewById<TextView>(R.id.remainderCount).visibility = View.GONE

                    itemView.setOnClickListener {
                        val intent = Intent(requireContext(), FamilyDetailActivity::class.java).apply{
                            putExtra("EXTRA_FAMILY_ID", family.id)
                        }

                        startActivity(intent)
                        Toast.makeText(requireContext(), "Berhasil Buka Detail ke ${family.name}", Toast.LENGTH_SHORT).show()
                    }

                    itemView.findViewById<Button>(R.id.joinButton).setOnClickListener {
                        Toast.makeText(requireContext(), "Berhasil bergabung ke ${family.name}", Toast.LENGTH_SHORT).show()
                    }

                    container?.addView(itemView)
                }
            }

            override fun onFailure(call: Call<BaseResponse<List<Families>>>, t: Throwable) {
                if (!isAdded) return
                Log.e("HOME_DISCOVER_FAMS", "Gagal: ${t.message}")
                Toast.makeText(requireContext(), "Gagal Menyambungkan ke Server", Toast.LENGTH_LONG).show()
            }
        })
    }
}