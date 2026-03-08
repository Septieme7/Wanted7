package com.example.matrixwanted

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Color
import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.text.SpannableString
import android.text.style.BackgroundColorSpan
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.RecyclerView
import com.example.matrixwanted.databinding.ActivityDetailBinding
import com.example.matrixwanted.databinding.DialogFullPhotoBinding
import com.example.matrixwanted.databinding.ItemPhotoBinding
import com.yalantis.ucrop.UCrop
import java.io.File

class DetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailBinding
    private lateinit var viewModel: PersonViewModel
    private var personId: Int = 0
    private var photoFile: File? = null
    private var mediaPlayer: MediaPlayer? = null
    private lateinit var photoAdapter: PhotoAdapter

    private val requestCameraPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) launchCamera() else Toast.makeText(this, "Permission refusée", Toast.LENGTH_SHORT).show()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        personId = intent.getIntExtra("PERSON_ID", 0)
        viewModel = ViewModelProvider(this)[PersonViewModel::class.java]

        photoAdapter = PhotoAdapter(
            onPhotoClick = { path -> 
                playRandomSound()
                val fileUri = Uri.fromFile(File(path))
                binding.photoPerson.setImageURI(fileUri)
                binding.photoPerson.startAnimation(AnimationUtils.loadAnimation(this, R.anim.bounce))
                showFullScreenPhoto(fileUri)
            },
            onDeleteClick = { path -> viewModel.deleteExtraPhoto(personId, path) }
        )
        binding.rvExtraPhotos.adapter = photoAdapter

        viewModel.getPersonById(personId).observe(this) { person ->
            person?.let { displayPerson(it) }
        }

        binding.btnTakePhoto.setOnClickListener { checkCameraPermissionAndLaunch() }
        binding.btnChoosePhoto.setOnClickListener {
            val pickIntent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
            startActivityForResult(pickIntent, REQUEST_PICK_IMAGE)
        }
        binding.btnUp.setOnClickListener { binding.scrollView.smoothScrollTo(0, 0) }

        binding.photoPerson.setOnClickListener {
            val person = viewModel.getPersonById(personId).value
            if (person != null && person.photoPath.isNotEmpty()) {
                showFullScreenPhoto(Uri.fromFile(File(person.photoPath)))
            }
        }
    }

    private fun showFullScreenPhoto(uri: Uri) {
        val dialogBinding = DialogFullPhotoBinding.inflate(layoutInflater)
        val dialog = AlertDialog.Builder(this, android.R.style.Theme_Black_NoTitleBar_Fullscreen)
            .setView(dialogBinding.root)
            .create()

        dialogBinding.photoView.setImageURI(uri)
        dialogBinding.btnClose.setOnClickListener { dialog.dismiss() }
        
        dialog.show()
    }

    private fun playRandomSound() {
        mediaPlayer?.release()
        val soundResId = resources.getIdentifier("soundofmurder${(1..36).random()}", "raw", packageName)
        if (soundResId != 0) {
            mediaPlayer = MediaPlayer.create(this, soundResId)
            mediaPlayer?.start()
        }
    }

    private fun checkCameraPermissionAndLaunch() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            launchCamera()
        } else {
            requestCameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    private fun launchCamera() {
        photoFile = File(cacheDir, "camera_${System.currentTimeMillis()}.jpg")
        val photoURI = FileProvider.getUriForFile(this, "$packageName.fileprovider", photoFile!!)
        val takeIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE).apply {
            putExtra(MediaStore.EXTRA_OUTPUT, photoURI)
            addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
        }
        startActivityForResult(takeIntent, REQUEST_IMAGE_CAPTURE)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == RESULT_OK) {
            when (requestCode) {
                REQUEST_IMAGE_CAPTURE -> photoFile?.let { startCrop(FileProvider.getUriForFile(this, "$packageName.fileprovider", it)) }
                REQUEST_PICK_IMAGE -> data?.data?.let { startCrop(it) }
                REQUEST_CROP -> UCrop.getOutput(data!!)?.let { uri ->
                    val finalPath = PhotoSaver.getNextFileName(this)
                    contentResolver.openInputStream(uri)?.use { input ->
                        File(finalPath).outputStream().use { output -> input.copyTo(output) }
                    }
                    viewModel.addExtraPhoto(personId, finalPath)
                    showFullScreenPhoto(Uri.fromFile(File(finalPath)))
                }
            }
        }
    }

    private fun startCrop(sourceUri: Uri) {
        val destUri = Uri.fromFile(File(cacheDir, "cropped_${System.currentTimeMillis()}.jpg"))
        UCrop.of(sourceUri, destUri)
            .withOptions(UCrop.Options().apply {
                setCompressionFormat(Bitmap.CompressFormat.PNG)
                setCompressionQuality(100)
            })
            .start(this, REQUEST_CROP)
    }

    private fun displayPerson(person: Person) {
        binding.tvName.text = person.name
        binding.tvDescription.text = applyRedactedSpans(person.description)
        binding.tvAgencyLabel.text = "RECHERCHÉ PAR : ${person.agency}"
        
        if (person.photoPath.isNotEmpty()) {
            binding.photoPerson.setImageURI(Uri.fromFile(File(person.photoPath)))
        }

        val photos = if (person.extraPhotos.isEmpty()) emptyList() else person.extraPhotos.split(",")
        photoAdapter.submitList(photos)
    }

    private fun applyRedactedSpans(text: String): SpannableString {
        val spannable = SpannableString(text)
        text.split(" ").forEach { word ->
            if (word.length > 8) {
                val start = text.indexOf(word)
                if (start != -1) spannable.setSpan(BackgroundColorSpan(Color.BLACK), start, start + word.length, 0)
            }
        }
        return spannable
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer?.release()
    }

    inner class PhotoAdapter(
        private val onPhotoClick: (String) -> Unit,
        private val onDeleteClick: (String) -> Unit
    ) : RecyclerView.Adapter<PhotoAdapter.PhotoViewHolder>() {
        private var photos = listOf<String>()
        fun submitList(newList: List<String>) { photos = newList; notifyDataSetChanged() }
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = PhotoViewHolder(ItemPhotoBinding.inflate(LayoutInflater.from(parent.context), parent, false))
        override fun onBindViewHolder(holder: PhotoViewHolder, position: Int) = holder.bind(photos[position])
        override fun getItemCount() = photos.size
        inner class PhotoViewHolder(private val b: ItemPhotoBinding) : RecyclerView.ViewHolder(b.root) {
            fun bind(path: String) {
                b.ivPhoto.setImageURI(Uri.fromFile(File(path)))
                b.ivPhoto.setOnClickListener { onPhotoClick(path) }
                b.btnDeletePhoto.setOnClickListener { onDeleteClick(path) }
            }
        }
    }

    companion object {
        private const val REQUEST_IMAGE_CAPTURE = 1
        private const val REQUEST_PICK_IMAGE = 2
        private const val REQUEST_CROP = 3
        fun newIntent(c: android.content.Context, id: Int) = Intent(c, DetailActivity::class.java).putExtra("PERSON_ID", id)
    }
}