package com.example.practice


import android.Manifest
import android.content.Context
import android.net.Uri
import android.os.Build
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Devices.PIXEL_7_PRO
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.example.practice.Data.AsciiTable
import com.example.practice.ui.theme.PracticeTheme
import com.example.practice.utils.bitmapToGrayscale
import com.example.practice.utils.converttobitmap
import com.example.practice.utils.grayToAscii
import com.example.practice.utils.resizeGray


val permissions = mutableListOf<String>().apply {
    add(Manifest.permission.READ_EXTERNAL_STORAGE)
}.toTypedArray()


@Composable
fun HomeScreen(modifier: Modifier,context: Context) {

    var text by remember { mutableStateOf("") }
    val imagestate = remember { mutableStateOf<Any?>(null) }
    val viewModel = viewModel<HomeViewModel>()
    val dialogqueue = viewModel.visibledialog
    var asciiWidth by remember { mutableStateOf(100f) }
    val permissionlauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
        onResult = { permss ->

            permss.keys.forEach { permissions ->
                viewModel.onpermissionresult(
                    permission = permissions,
                    permss[permissions] == true
                )
            }
        },
    )


    val photopickerlauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        imagestate.value = uri

    }
    Column(
        modifier = modifier,
        Arrangement.Center,
        Alignment.CenterHorizontally
    ) {

        Text("Preview Image")

        AsyncImage(
            model = imagestate.value,
            contentDescription = "Preview",
            Modifier.size(250.dp),
            contentScale = ContentScale.FillBounds
            )
        Spacer(Modifier.height(8.dp))
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        )
        {
            Text("Chooose an Image")
            Spacer(Modifier.width(8.dp))
            Button(onClick = {
                when {
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> {
                        photopickerlauncher.launch(
                            PickVisualMediaRequest(
                                ActivityResultContracts.PickVisualMedia.ImageOnly
                            )
                        )
                    }

                    else -> {
                        permissionlauncher.launch(
                            permissions
                        )
                    }

                }


            }
            ) {
                Text("Load Image")
            }
        }
        Spacer(Modifier.height(8.dp))

        TextField(
            value = text, onValueChange = { text = it },
            Modifier
                .fillMaxWidth()
                .height(400.dp)
        )

        Spacer(Modifier.height(8.dp))
        Text("Width: ${asciiWidth.toInt()}")

        Slider(
            value = asciiWidth,
            onValueChange = { asciiWidth = it },
            valueRange = 40f..200f
        )
        Spacer(Modifier.height(8.dp))
        Button(onClick = {

            val uri = imagestate.value?: return@Button
            val bitmap = converttobitmap(context = context,uri as Uri)
            val greyimg= bitmapToGrayscale(bitmap)
            val resized = resizeGray(greyimg, newWidth = asciiWidth.toInt())
            val ascii = grayToAscii(
                resized,
                AsciiTable().greyLevels10
            )

            text = ascii
        }) {
            Text("Convert")
        }

    }
}


@Preview(device = PIXEL_7_PRO, showBackground = true, showSystemUi = true)
@Composable
fun HomeScreenLight() {
    PracticeTheme() {

    }
}