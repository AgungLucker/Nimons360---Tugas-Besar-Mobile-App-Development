package com.example.myapplication

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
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
import com.google.android.material.floatingactionbutton.FloatingActionButton
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class HomeFragment : Fragment() {

    private lateinit var adapter: HomeAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        //TODO: EMPTY STATE DAN LOADING STATE JANGAN LUPAA
        view.findViewById<TextView>(R.id.profileIcon).setOnClickListener {
            val intent = Intent(requireContext(), ProfileActivity::class.java)
            startActivity(intent)
        }


        val service = ServiceBuilder.buildService(RestApi::class.java)

        val rv: RecyclerView = view.findViewById(R.id.rv)
        rv.layoutManager = LinearLayoutManager(requireContext())
        adapter = HomeAdapter(listOf())
        rv.adapter = adapter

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


                Log.d("HOME_MY_FAMS", "Response code: ${response.code()}")
                Log.d("HOME_MY_FAMS", "Response body: ${response.body()}")
                Log.d("HOME_MY_FAMS", "Error body: ${response.errorBody()?.string()}")

                val body = response.body()
                Log.d("HOME_MY_FAMS", "Status: ${body?.status}")
                Log.d("HOME_MY_FAMS", "Data: ${body?.data}")

                adapter.updateData(body?.data ?: listOf())
            }

            override fun onFailure(call: Call<BaseResponse<List<Families>>>, t: Throwable) {
                if (!isAdded) return
                Log.e("HOME_MY_FAMS", "Gagal: ${t.message}")
                Log.e("HOME_MY_FAMS", "Cause: ${t.cause}")
                Toast.makeText(requireContext(), "Gagal Menyambungkan ke Server, silahkan cek koneksi internet anda", Toast.LENGTH_LONG).show()
            }
        })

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

                Log.d("HOME_DISCOVER_FAMS", "Response code: ${response.code()}")
                Log.d("HOME_DISCOVER_FAMS", "Response body: ${response.body()}")
                Log.d("HOME_DISCOVER_FAMS", "Error body: ${response.errorBody()?.string()}")

                val body = response.body()
                val container = view.findViewById<LinearLayout>(R.id.containerRandFam)

                Log.d("HOME_DISCOVER_FAMS", "Status: ${body?.status}")
                Log.d("HOME_DISCOVER_FAMS", "Data: ${body?.data}")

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
                            backgroundTintList = ColorStateList.valueOf(getColorByIndex(member?.id ?: 0))
                        }
                    }

                    itemView.findViewById<TextView>(R.id.remainderCount).apply {
                        visibility = View.GONE
                    }

                    itemView.setOnClickListener {
                        Toast.makeText(requireContext(), "Berhasil Buka Detail ke ${family.name}", Toast.LENGTH_SHORT).show()
                    }

                    itemView.findViewById<Button>(R.id.joinButton).setOnClickListener {
                        Toast.makeText(requireContext(), "Berhasil bergabung ke ${family.name}", Toast.LENGTH_SHORT).show()
                    }

                    container.addView(itemView)
                }
            }

            override fun onFailure(call: Call<BaseResponse<List<Families>>>, t: Throwable) {
                if (!isAdded) return
                Log.e("HOME_DISCOVER_FAMS", "Gagal: ${t.message}")
                Log.e("HOME_DISCOVER_FAMS", "Cause: ${t.cause}")
                Toast.makeText(requireContext(), "Gagal Menyambungkan ke Server, silahkan cek koneksi internet anda", Toast.LENGTH_LONG).show()
            }
        })


    }

    override fun onResume() {
        super.onResume()
        updateProfileIcon()
    }

    private fun updateProfileIcon() {
        val fullName = SharedDataManager.get().getString("fullname", "") ?: ""
        if (fullName.isNotEmpty()) {
            view?.findViewById<TextView>(R.id.profileIcon)?.text = fullName.take(1).uppercase()
        }
    }

    private fun handleSessionExpired() {
        val prefs = SharedDataManager.get()
        prefs.edit().clear().apply()
        val intent = Intent(requireContext(), LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        activity?.finish()
    }

    private fun getColorByIndex(id: Int): Int {
        val colors = listOf(
            Color.parseColor("#FF5733"),
            Color.parseColor("#33A1FF"),
            Color.parseColor("#28B463"),
            Color.parseColor("#AF7AC5")
        )
        return colors[id % colors.size]
    }
}