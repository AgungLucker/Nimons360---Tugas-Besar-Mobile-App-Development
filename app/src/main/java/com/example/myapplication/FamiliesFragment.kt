package com.example.myapplication

import android.content.Intent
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
import androidx.room.Room
import com.example.myapplication.databinding.FragmentFamiliesBinding
import com.example.myapplication.gsonDataSerializer.BaseResponse
import com.example.myapplication.gsonDataSerializer.Families
import com.example.myapplication.local.AppDatabase
import com.example.myapplication.local.PinnedFamilyDao
import com.example.myapplication.local.PinnedFamilyEntity
import com.example.myapplication.service.RestApi
import com.example.myapplication.service.ServiceBuilder
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.concurrent.Executors

class FamiliesFragment: Fragment(){
    private val dbExecutor = Executors.newSingleThreadExecutor()
    private enum class Mode { MY_FAMILIES, ALL }
    private val pinnedFamilyIds = mutableSetOf<Int>()
    private var _binding: FragmentFamiliesBinding? = null
    private val binding get() = _binding!!
    private var currentMode: Mode = Mode.MY_FAMILIES

    private var myFamilies: List<Families> = emptyList()
    private var allFamilies: List<Families> = emptyList()

    private lateinit var adapter: FamilyListAdapter
    private lateinit var pinnedDao: PinnedFamilyDao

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

        val db = Room.databaseBuilder(
            requireContext().applicationContext,
            AppDatabase::class.java, "families.db"
        ).addMigrations(AppDatabase.MIGRATION_1_2).build()

        pinnedDao = db.pinnedFamilyDao()

        setupRecyclerView()
        setupListeners()
        updateButtons()
    }

    override fun onResume() {
        super.onResume()
        refreshPinnedFromDb()
        loadMyFamilies()
        loadAllFamilies()
    }

    private fun setupRecyclerView(){
        adapter = FamilyListAdapter(
            onPinClick = { family ->
                togglePin(family)
            },
            onItemClick = { family ->
                navigateToFamilyDetail(family.id)
            }
        )

        binding.rvFamilies.layoutManager = LinearLayoutManager(requireContext())
        binding.rvFamilies.adapter = adapter
    }

    private fun navigateToFamilyDetail(familyId: Int){
        val intent = Intent(requireContext(), FamilyDetailActivity::class.java).apply{
            putExtra("EXTRA_FAMILY_ID", familyId)
        }

        startActivity(intent)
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


        adapter.submitList(
            filtered,
            pinnedFamilyIds,
            showSectionHeaders = true
        )
    }

    private fun refreshPinnedFromDb(){
        dbExecutor.execute {
            val ids = pinnedDao.getAllPinnedIds().toSet()
            requireActivity().runOnUiThread {
                pinnedFamilyIds.clear()
                pinnedFamilyIds.addAll(ids)
                applyFilterAndRender()
            }
        }
    }

    private fun togglePin(family: Families){
        dbExecutor.execute{
            val currentPinned = pinnedDao.isPinned(familyId = family.id)

            if (currentPinned){
                pinnedDao.deletePinned(family.id)
            } else{
                pinnedDao.insertPinned(PinnedFamilyEntity(family.id))
            }

            val ids = pinnedDao.getAllPinnedIds().toSet()

            requireActivity().runOnUiThread {
                pinnedFamilyIds.clear()
                pinnedFamilyIds.addAll(ids)
                applyFilterAndRender()
            }
        }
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