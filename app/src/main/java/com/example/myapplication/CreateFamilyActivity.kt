package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.myapplication.gsonDataSerializer.BaseResponse
import com.example.myapplication.gsonDataSerializer.CreateFamilyRequest
import com.example.myapplication.gsonDataSerializer.Families
import com.example.myapplication.service.RestApi
import com.example.myapplication.service.ServiceBuilder
import retrofit2.Call
import retrofit2.Response
import retrofit2.Callback

class CreateFamilyActivity: AppCompatActivity(){
    private lateinit var nameInput: EditText
    private lateinit var familyIconPreview: ImageView
    private lateinit var textCancel: TextView
    private lateinit var textCreate: TextView
    private lateinit var iconGrid: RecyclerView

    private val iconUrls = listOf(
        "https://mad.labpro.hmif.dev/assets/family_icon_1.png",
        "https://mad.labpro.hmif.dev/assets/family_icon_2.png",
        "https://mad.labpro.hmif.dev/assets/family_icon_3.png",
        "https://mad.labpro.hmif.dev/assets/family_icon_4.png",
        "https://mad.labpro.hmif.dev/assets/family_icon_5.png",
        "https://mad.labpro.hmif.dev/assets/family_icon_6.png",
        "https://mad.labpro.hmif.dev/assets/family_icon_7.png",
        "https://mad.labpro.hmif.dev/assets/family_icon_8.png")

    private var selectedIconUrl: String = iconUrls.first()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.family_create)

        nameInput = findViewById(R.id.family_name_input)
        familyIconPreview = findViewById(R.id.family_icon)
        textCreate = findViewById(R.id.text_create)
        textCancel = findViewById(R.id.text_cancel)
        iconGrid = findViewById(R.id.icon_grid)

        setupIconGrid()
        bindActions()
    }

    private fun setupIconGrid(){
        iconGrid.layoutManager = GridLayoutManager(this, 4)
        iconGrid.adapter = FamilyIconAdapter(iconUrls) { selectedUrl ->
            selectedIconUrl = selectedUrl
            Glide.with(this).load(selectedIconUrl).into(familyIconPreview)
        }

        Glide.with(this).load(selectedIconUrl).into(familyIconPreview)
    }


    private fun bindActions(){
        textCreate.setOnClickListener {
            submitCreateFamily() }
        textCancel.setOnClickListener { finish() }
    }

    private fun submitCreateFamily(){
        val name = nameInput.text.toString().trim()
        if (name.isBlank()){
            nameInput.error = "Family name wajib diisi"
            return
        }

        val service = ServiceBuilder.buildService(RestApi::class.java)
        val request = CreateFamilyRequest(name=name, iconUrl=selectedIconUrl)

        setSubmitEnabled(false)

        service.createFamily(request).enqueue(object: Callback<BaseResponse<Families>>{
            override fun onResponse(
                call: Call<BaseResponse<Families>>,
                response: Response<BaseResponse<Families>>
            ){
                setSubmitEnabled(true)

                if (response.code() == 401){
                    handleSessionExpired()
                    return
                }

                val createdFam = response.body()?.data

                if (response.isSuccessful && createdFam != null){
                    Toast.makeText(
                        this@CreateFamilyActivity,
                        "Family berhasil dibuat: ${createdFam.name}",
                        Toast.LENGTH_SHORT
                    ).show()

//                    TODO ARAH KE MANA
                    val intent = Intent(this@CreateFamilyActivity, FamilyDetailActivity::class.java).apply{
                        putExtra("EXTRA_FAMILY_ID", createdFam.id)
                    }
                    startActivity(intent)
                    finish()
                } else{
                    Toast.makeText(
                        this@CreateFamilyActivity,
                        response.body()?.message ?: "Gagal membuat family",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }

            override fun onFailure(p0: Call<BaseResponse<Families>?>, p1: Throwable) {
                setSubmitEnabled(true)
                Toast.makeText(
                    this@CreateFamilyActivity,
                    "Tidak bisa terhubung ke server",
                    Toast.LENGTH_LONG
                ).show()
            }
        })

    }

    private fun setSubmitEnabled(enabled: Boolean){
        textCreate.isEnabled = enabled
        textCreate.alpha = if (enabled) 1f else 0.5f
    }


}

