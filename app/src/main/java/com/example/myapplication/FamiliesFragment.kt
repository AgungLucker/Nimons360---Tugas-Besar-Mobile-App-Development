package com.example.myapplication

import android.content.res.ColorStateList
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.myapplication.databinding.FragmentFamiliesBinding
import com.example.myapplication.gsonDataSerializer.BaseResponse
import com.example.myapplication.gsonDataSerializer.Families
import com.example.myapplication.service.RestApi
import com.example.myapplication.service.ServiceBuilder
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class FamiliesFragment: Fragment(){
    private enum class Mode { MY_FAMILIES, ALL }
    private val pinnedFamilyIds = mutableSetOf<Int>()
    private var _binding: FragmentFamiliesBinding? = null
    private val binding get() = _binding!!
    private var currentMode: Mode = Mode.MY_FAMILIES

    private var myFamilies: List<Families> = emptyList()
    private var allFamilies: List<Families> = emptyList()

    private lateinit var adapter: FamiliyListAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFamiliesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupListeners()
        updateButtons()

        loadAllFamilies()
        loadMyFamilies()
    }

    override fun onResume() {
        super.onResume()
        loadMyFamilies()
        loadAllFamilies()
    }

    private fun setupRecyclerView(){
        adapter = FamiliyListAdapter{ family ->
            if (family.id in pinnedFamilyIds) pinnedFamilyIds.remove(family.id)
            else pinnedFamilyIds.add(family.id)
            applyFilterAndRender()
        }
        binding.rvFamilies.layoutManager = LinearLayoutManager(requireContext())
        binding.rvFamilies.adapter = adapter
    }

    private fun setupListeners(){
        binding.btnAll.setOnClickListener {
            if (currentMode == Mode.ALL) return@setOnClickListener
            currentMode = Mode.ALL
            updateButtons()
            applyFilterAndRender()
        }

        binding.btnMyFamilies.setOnClickListener {
            if (currentMode == Mode.MY_FAMILIES) return@setOnClickListener
            currentMode = Mode.MY_FAMILIES
            updateButtons()
            applyFilterAndRender()
        }

        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) = applyFilterAndRender()
        })
    }

    private fun updateButtons(){
        val blue = ColorStateList.valueOf(0xFF1967D2.toInt())
        val white = ColorStateList.valueOf(0xFFFFFFFF.toInt())

        if (currentMode == Mode.ALL){
            binding.btnAll.backgroundTintList = blue
            binding.btnAll.setTextColor(0xFFFFFFFF.toInt())

            binding.btnMyFamilies.backgroundTintList = white
            binding.btnMyFamilies.setTextColor(0xFF1A1A1A.toInt())
        }else {
            binding.btnMyFamilies.backgroundTintList = blue
            binding.btnMyFamilies.setTextColor(0xFFFFFFFF.toInt())

            binding.btnAll.backgroundTintList = white
            binding.btnAll.setTextColor(0xFF1A1A1A.toInt())
        }
    }

    private fun applyFilterAndRender(){
        val query = binding.etSearch.text?.toString()?.trim().orEmpty()
        val source = if (currentMode == Mode.ALL) allFamilies else myFamilies

        val filtered = if (query.isBlank()){
            source
        } else{
            source.filter { it.name.contains(query, ignoreCase = true) }
        }

        val myIds = myFamilies.map{it.id}.toSet()

        adapter.submitList(
            items = filtered,
            pinnedFamilyIds,
            showingMyFamilies = currentMode == Mode.MY_FAMILIES
        )
    }

    private fun loadMyFamilies(){
        val service = ServiceBuilder.buildService(RestApi::class.java)
        service.allMyFamilies().enqueue(object: Callback<BaseResponse<List<Families>>>{
            override fun onResponse(
                call: Call<BaseResponse<List<Families>>?>,
                response: Response<BaseResponse<List<Families>>?>
            ) {
                if (response.code() == 401){
                    handleSessionExpired()
                    return
                }

                myFamilies = response.body()?.data.orEmpty()
                pinnedFamilyIds.clear()
                pinnedFamilyIds.addAll(myFamilies.map { it.id })
                if (currentMode == Mode.MY_FAMILIES) applyFilterAndRender()
            }

            override fun onFailure(p0: Call<BaseResponse<List<Families>>?>, p1: Throwable) {
                Toast.makeText(requireContext(), "Failed to load Families", Toast.LENGTH_SHORT).show()
            }
        })

    }

    private fun loadAllFamilies() {
        val service = ServiceBuilder.buildService(RestApi::class.java)
        service.allFamilies().enqueue(object : Callback<BaseResponse<List<Families>>> {
            override fun onResponse(
                call: Call<BaseResponse<List<Families>>>,
                response: Response<BaseResponse<List<Families>>>
            ) {
                if (response.code() == 401) {
                    handleSessionExpired()
                    return
                }

                allFamilies = response.body()?.data.orEmpty()
                if (currentMode == Mode.ALL) applyFilterAndRender()
            }

            override fun onFailure(call: Call<BaseResponse<List<Families>>>, t: Throwable) {
                if (!isAdded) return
                Toast.makeText(requireContext(), "Failed to load all families", Toast.LENGTH_SHORT).show()
            }
        })
    }

    override fun onDestroyView() {
        binding.rvFamilies.adapter = null
        _binding = null
        super.onDestroyView()
    }
}