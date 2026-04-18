package com.example.myapplication
import androidx.appcompat.app.AlertDialog
import android.app.Fragment
import android.content.ClipData
import android.content.ClipboardManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updateLayoutParams
import androidx.core.view.updatePadding
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.myapplication.databinding.DialogFamilyJoinBinding
import com.example.myapplication.databinding.FamilyDetailNavbarBinding
import com.example.myapplication.databinding.FragmentFamilyDetailMemberBinding
import com.example.myapplication.databinding.FragmentFamilyDetailNonmemberBinding
import com.example.myapplication.gsonDataSerializer.BaseResponse
import com.example.myapplication.gsonDataSerializer.Families
import com.example.myapplication.gsonDataSerializer.LeaveFamilyRequest
import com.example.myapplication.service.RestApi
import com.example.myapplication.service.ServiceBuilder
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class FamilyDetailActivity: BaseActivity() {
    private lateinit var service: RestApi
    private var familyId: Int = -1
    private var myUserId: Int? = null

    private lateinit var familyDetailMemberBinding: FragmentFamilyDetailMemberBinding
    private lateinit var familyDetailNonMemberBinding: FragmentFamilyDetailNonmemberBinding
    private fun applySystemBarsInsets(root: View) {
        ViewCompat.setOnApplyWindowInsetsListener(root) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(
                v.paddingLeft,
                bars.top,
                v.paddingRight,
                bars.bottom
            )
            insets
        }
        ViewCompat.requestApplyInsets(root)
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        familyDetailMemberBinding = FragmentFamilyDetailMemberBinding.inflate(layoutInflater)
        familyDetailNonMemberBinding = FragmentFamilyDetailNonmemberBinding.inflate(layoutInflater)

        familyId = intent.getIntExtra("EXTRA_FAMILY_ID", -1)

        service = ServiceBuilder.buildService(RestApi::class.java)
        myUserId = SharedDataManager.get().getString("userId", null)?.toIntOrNull()

        fetchFamilyDetail()
    }

    private fun  fetchFamilyDetail(){
        service.getFamilyDetail(familyId).enqueue(object : Callback<BaseResponse<Families>> {
            override fun onResponse(
                call: Call<BaseResponse<Families>>,
                response: Response<BaseResponse<Families>>
            ) {
                if (response.code() == 401 || response.code() == 409) {
                    handleSessionExpired()
                    return
                }

                val family = response.body()?.data
                if (!response.isSuccessful || family == null) {
                    return
                }

                val isMember = myUserId != null && family.isMember
                if (isMember) {
                    renderMemberLayout(family)
                } else {
                    renderNonMemberLayout(family)
                }
            }

            override fun onFailure(call: Call<BaseResponse<Families>>, t: Throwable) {

            }
        })
    }

    private fun renderMemberLayout(family: Families){

        setContentView(familyDetailMemberBinding.root)

        bindCommonHeader(familyDetailMemberBinding.navbar, family)

        familyDetailMemberBinding.familyName.text = family.name
        familyDetailMemberBinding.familyMeta.text = buildFamilyMeta(family)
        Glide.with(this).load(family.iconUrl).into(familyDetailMemberBinding.iconFamily)

        familyDetailMemberBinding.tvFamilyCode.text = family.familyCode

        familyDetailMemberBinding.btnCopy.setOnClickListener {
            val code = family.familyCode
            val clipboard = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newPlainText("family_code", code))
            Toast.makeText(this, "Kode berhasil disalin", Toast.LENGTH_SHORT).show()
        }

        familyDetailMemberBinding.leaveBtn.setOnClickListener {
            confirmLeaveFamily()
        }

        setupMemberList(family)
        applySystemBarsInsets(familyDetailMemberBinding.root)
    }


    private fun renderNonMemberLayout(family: Families){

        setContentView(familyDetailNonMemberBinding.root)

        bindCommonHeader(familyDetailNonMemberBinding.navbar, family)
        familyDetailNonMemberBinding.familyName.text = family.name
        familyDetailNonMemberBinding.familyMeta.text = buildFamilyMeta(family)
        Glide.with(this).load(family.iconUrl).into(familyDetailNonMemberBinding.iconFamily)

        familyDetailNonMemberBinding.joinBtn.setOnClickListener {
            showJoinDialog()
        }

        setupMemberList(family)
        applySystemBarsInsets(familyDetailNonMemberBinding.root)

    }

    private fun setupMemberList(family: Families) {
        val recyclerView = findViewById<RecyclerView>(R.id.member_list)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = MemberListAdapter(family.members, myUserId)
    }

    private fun bindCommonHeader(navbarBinding: FamilyDetailNavbarBinding, family: Families){
        navbarBinding.textTitle.text = family.name
        navbarBinding.backButton.setOnClickListener { finish() }
    }

    private fun buildFamilyMeta(family: Families): String {
        return "${family.members.size} members Created on: ${family.createdAt.toString().slice(0..9)}"
    }

    private fun showJoinDialog(){
        val dialogBinding = DialogFamilyJoinBinding.inflate(layoutInflater)

        val dialog = AlertDialog.Builder(this)
            .setView(dialogBinding.root)
            .setCancelable(false)
            .create()

        dialogBinding.btnCancel.setOnClickListener{dialog.dismiss()}

        dialogBinding.btnJoin.setOnClickListener {
            val code = dialogBinding.etCode.text.toString().trim().uppercase()

            if (code.length != 6){
                dialogBinding.etCode.error = "Kode harus 6 karakter"
                return@setOnClickListener
            }

            postJoinFamily(code, dialog)
        }

        dialog.show()
        dialog.window?.setLayout(
            (resources.displayMetrics.widthPixels * 0.92).toInt(),
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }

    private fun postJoinFamily(code: String, dialog: AlertDialog){
        val request = JoinFamilyRequest(familyId, code)

        service.joinFamily(request).enqueue(object : Callback<BaseResponse<Any>> {
            override fun onResponse(
                call: Call<BaseResponse<Any>>,
                response: Response<BaseResponse<Any>>
            ) {
                if (response.code() == 401 || response.code() == 409) {
                    handleSessionExpired()
                    return
                }

                if (response.isSuccessful) {
                    dialog.dismiss()
                    fetchFamilyDetail()
                }
            }

            override fun onFailure(call: Call<BaseResponse<Any>>, t: Throwable) {
            }
        })
    }

    private fun confirmLeaveFamily(){
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Leave Family")
            .setMessage("Yakin ingin keluar dari family ini?")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Keluar") { _, _ ->
                postLeaveFamily()
            }
            .show()
    }

    private fun postLeaveFamily() {
        service.leaveFamily(LeaveFamilyRequest(familyId)).enqueue(object : Callback<BaseResponse<Any>> {
            override fun onResponse(
                call: Call<BaseResponse<Any>>,
                response: Response<BaseResponse<Any>>
            ) {
                if (response.code() == 401 || response.code() == 409) {
                    handleSessionExpired()
                    return
                }

                if (response.isSuccessful) {
                    fetchFamilyDetail()
                }
            }

            override fun onFailure(call: Call<BaseResponse<Any>>, t: Throwable) {

            }
        })
    }
}