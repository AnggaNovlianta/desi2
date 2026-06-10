package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.Agenda
import com.example.data.ChatMessage
import com.example.data.Invitation
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DesiApp(viewModel: DesiViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val authState by viewModel.authState.collectAsStateWithLifecycle()

    MyApplicationTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            AnimatedContent(
                targetState = currentScreen,
                transitionSpec = {
                    fadeIn() togetherWith fadeOut()
                },
                label = "ScreenTransition"
            ) { screen ->
                when (screen) {
                    DesiScreen.Login -> LoginScreen(viewModel)
                    DesiScreen.Register -> RegisterScreen(viewModel)
                    DesiScreen.WaitingApproval -> WaitingApprovalScreen(viewModel)
                    DesiScreen.Dashboard -> DashboardScreen(viewModel)
                    DesiScreen.InvitationDetail -> InvitationDetailScreen(viewModel)
                    else -> LoginScreen(viewModel)
                }
            }
        }
    }
}

@Composable
fun LoginScreen(viewModel: DesiViewModel) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val authState by viewModel.authState.collectAsStateWithLifecycle()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        EmeraldPrimary.copy(alpha = 0.15f),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 450.dp)
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Elegant LOGO Emblem
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(EmeraldPrimary, EmeraldDark)
                        )
                    )
                    .border(2.dp, AmberGold, RoundedCornerShape(24.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AccountBalance,
                    contentDescription = "Logo DPRD",
                    tint = AmberGold,
                    modifier = Modifier.size(48.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "DESI",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = EmeraldPrimary,
                letterSpacing = 2.sp,
                fontFamily = FontFamily.Serif
            )
            Text(
                text = "Delegasi Elektronik & Sekretariat Interaktif",
                fontSize = 14.sp,
                color = LightText,
                fontWeight = FontWeight.Normal,
                textAlign = TextAlign.Center
            )
            Text(
                text = "DPRD KOTA PRABUMULIH",
                fontSize = 12.sp,
                color = AmberGold,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(top = 2.dp)
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Card Form Container
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("login_form_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Masuk ke Sistem",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.align(Alignment.Start)
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Alamat Email") },
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = "Email Icon", tint = EmeraldPrimary) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("username_input"),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = EmeraldPrimary,
                            focusedLabelColor = EmeraldPrimary
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Kata Sandi") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Lock Icon", tint = EmeraldPrimary) },
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("password_input"),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = EmeraldPrimary,
                            focusedLabelColor = EmeraldPrimary
                        )
                    )

                    if (authState.error != null) {
                        Text(
                            text = authState.error ?: "",
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier
                                .padding(top = 12.dp)
                                .fillMaxWidth(),
                            textAlign = TextAlign.Start
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = { viewModel.login(email, password) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("login_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldPrimary,
                            contentColor = Color.White
                        )
                    ) {
                        if (authState.isLoading) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                        } else {
                            Text("MASUK", fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Belum punya akun? ", fontSize = 14.sp)
                        Text(
                            text = "Daftar Sekarang",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldPrimary,
                            modifier = Modifier
                                .clickable {
                                    viewModel.resetRegisterForm()
                                    viewModel.setScreen(DesiScreen.Register)
                                }
                                .padding(4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // DEMO FILLER PANEL for Easy Evaluation
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = EmeraldPrimary.copy(alpha = 0.08f)),
                border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.2f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Demo Akun Uji Coba (Pra-Terdaftar):",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = EmeraldPrimary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        SuggestionChip(
                            onClick = {
                                email = "sekwan@desi.go.id"
                                password = "sekwanadmin"
                            },
                            label = { Text("1. Sekwan (Admin)", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                        )
                        SuggestionChip(
                            onClick = {
                                email = "apriansyah@desi.go.id"
                                password = "password"
                            },
                            label = { Text("2. Anggota DPRD", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                        )
                        SuggestionChip(
                            onClick = {
                                email = "roni@desi.go.id"
                                password = "password"
                            },
                            label = { Text("3. Staff DPRD", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RegisterScreen(viewModel: DesiViewModel) {
    val formState by viewModel.registerForm.collectAsStateWithLifecycle()
    
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("Anggota DPRD") } // or "Staff DPRD"
    var nipOrId by remember { mutableStateOf("") }
    var factionOrDivision by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        EmeraldPrimary.copy(alpha = 0.15f),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 500.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "FORM PENDAFTARAN DESI",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = EmeraldPrimary
            )
            Text(
                text = "Lengkapi data untuk memperoleh persetujuan Sekwan Admin",
                fontSize = 13.sp,
                color = LightText,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Nama Lengkap beserta Gelar") },
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = "Name", tint = EmeraldPrimary) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email Resmi") },
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = "Email", tint = EmeraldPrimary) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Kata Sandi") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Lock", tint = EmeraldPrimary) },
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // ROLE SELECTOR
                    Text(
                        text = "Pilih Peran Anggota DPRD / Staff Resmi:",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldPrimary,
                        modifier = Modifier.align(Alignment.Start)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        listOf("Anggota DPRD", "Staff DPRD").forEach { roleOption ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (role == roleOption) EmeraldPrimary else EmeraldPrimary.copy(
                                            alpha = 0.08f
                                        )
                                    )
                                    .clickable { role = roleOption }
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = roleOption,
                                    color = if (role == roleOption) Color.White else EmeraldPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = nipOrId,
                        onValueChange = { nipOrId = it },
                        label = { Text(if (role == "Anggota DPRD") "Nomor Anggota Dewan" else "NIP / Nomor Pegawai") },
                        leadingIcon = { Icon(Icons.Default.Badge, contentDescription = "Badge", tint = EmeraldPrimary) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = factionOrDivision,
                        onValueChange = { factionOrDivision = it },
                        label = { Text(if (role == "Anggota DPRD") "Faksi Politik (Contoh: Golkar)" else "Bagian / Divisi Kerja") },
                        leadingIcon = { Icon(Icons.Default.CorporateFare, contentDescription = "Division", tint = EmeraldPrimary) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    if (formState.error != null) {
                        Text(
                            text = formState.error ?: "",
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .padding(top = 10.dp)
                                .fillMaxWidth(),
                            textAlign = TextAlign.Start
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            viewModel.updateRegisterForm {
                                it.copy(
                                    name = name,
                                    email = email,
                                    password = password,
                                    role = role,
                                    nipOrId = nipOrId,
                                    factionOrDivision = factionOrDivision
                                )
                            }
                            viewModel.register()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                    ) {
                        Text("DAFTAR SEKARANG", fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    TextButton(
                        onClick = { viewModel.setScreen(DesiScreen.Login) }
                    ) {
                        Text("KEMBALI KE LOGIN", color = AmberGold, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun WaitingApprovalScreen(viewModel: DesiViewModel) {
    val authState by viewModel.authState.collectAsStateWithLifecycle()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        AmberGold.copy(alpha = 0.15f),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 450.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(RoundedCornerShape(50.dp))
                    .background(AmberGold.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PendingActions,
                    contentDescription = "Pending Approval",
                    tint = AmberGold,
                    modifier = Modifier.size(56.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Pendaftaran Berhasil!",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = EmeraldPrimary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Akun Anda sedang diverifikasi. Sesuai peraturan, Sekwan (Sekretaris Dewan) DPRD Prabumulih harus menyetujui pendaftaran Anda secara administratif sebelum Anda diizinkan masuk ke aplikasi DESI.",
                fontSize = 14.sp,
                color = LightText,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 12.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Details card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text("Detail Pengajuan:", fontWeight = FontWeight.Bold, color = EmeraldPrimary, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• Nama: ${authState.currentUserName}", fontSize = 13.sp)
                    Text("• Email: ${authState.currentUserEmail}", fontSize = 13.sp)
                    Text("• Peran: ${authState.currentUserRole}", fontSize = 13.sp)
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = { viewModel.checkUserApprovalStatus(authState.currentUserId ?: 0) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
            ) {
                Text("PERIKSA STATUS PERSETUJUAN", fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = { viewModel.logout() },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red)
            ) {
                Text("KEMBALI KE LOGIN / KELUAR", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun DashboardScreen(viewModel: DesiViewModel) {
    val authState by viewModel.authState.collectAsStateWithLifecycle()
    var selectedTab by remember { mutableStateOf(0) } // 0: Beranda, 1: Agenda, 2: Undangan, 3: Chat

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 4.dp
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                    label = { Text("Beranda", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = EmeraldPrimary,
                        selectedTextColor = EmeraldPrimary,
                        indicatorColor = EmeraldPrimary.copy(alpha = 0.1f)
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.CalendarMonth, contentDescription = "Agenda") },
                    label = { Text("Agenda", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = EmeraldPrimary,
                        selectedTextColor = EmeraldPrimary,
                        indicatorColor = EmeraldPrimary.copy(alpha = 0.1f)
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.Mail, contentDescription = "Undangan") },
                    label = { Text("Undangan", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = EmeraldPrimary,
                        selectedTextColor = EmeraldPrimary,
                        indicatorColor = EmeraldPrimary.copy(alpha = 0.1f)
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Default.Forum, contentDescription = "Chat") },
                    label = { Text("Chat", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = EmeraldPrimary,
                        selectedTextColor = EmeraldPrimary,
                        indicatorColor = EmeraldPrimary.copy(alpha = 0.1f)
                    )
                )
            }
        },
        topBar = {
            Column {
                Row(
                    modifier = Modifier
                        .statusBarsPadding()
                        .fillMaxWidth()
                        .background(EmeraldPrimary)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(AmberGold),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccountBalance,
                                contentDescription = "Emblem",
                                tint = EmeraldPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "DESI PRABUMULIH",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = when (selectedTab) {
                                    0 -> "Beranda & Approval"
                                    1 -> "Agenda Kerja DPRD"
                                    2 -> "Undangan Rapat Dewan"
                                    else -> "Ruang Interaktif"
                                },
                                color = AmberGold,
                                fontWeight = FontWeight.Medium,
                                fontSize = 11.sp
                            )
                        }
                    }

                    // Logout Button
                    IconButton(
                        onClick = { viewModel.logout() }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Logout,
                            contentDescription = "Logout",
                            tint = Color.White
                        )
                    }
                }
                
                // Welcome user banner
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(EmeraldDark)
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Aktif: ${authState.currentUserName}",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(AmberGold)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = authState.currentUserRole,
                            color = EmeraldDark,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> BerandaTab(viewModel)
                1 -> AgendaTab(viewModel)
                2 -> UndanganTab(viewModel)
                3 -> ChatTab(viewModel)
            }
        }
    }
}

@Composable
fun BerandaTab(viewModel: DesiViewModel) {
    val authState by viewModel.authState.collectAsStateWithLifecycle()
    val pendingBySekwan by viewModel.pendingUsers.collectAsStateWithLifecycle()
    val agendas by viewModel.allAgendas.collectAsStateWithLifecycle()
    val invitations by viewModel.allInvitations.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome Banner Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = EmeraldPrimary.copy(alpha = 0.08f)),
                border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.15f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.LiveHelp,
                        contentDescription = "Tips",
                        tint = EmeraldPrimary,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Sekretariat Digital",
                            fontWeight = FontWeight.Bold,
                            color = EmeraldPrimary,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "DESI membantu Sekwan menyusun administrasi DPRD secara cepat dibantu teknologi Google Generative AI.",
                            fontSize = 12.sp,
                            color = LightText
                        )
                    }
                }
            }
        }

        // STATS SUMMARY ROW
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Text("Agenda Rapat", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = LightText)
                        Text("${agendas.size}", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = EmeraldPrimary)
                    }
                }
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Text("Undangan Aktif", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = LightText)
                        Text("${invitations.size}", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = EmeraldPrimary)
                    }
                }
                if (authState.currentUserRole == "Sekwan Admin") {
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Text("Pending Daftar", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = LightText)
                            Text("${pendingBySekwan.size}", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.Red)
                        }
                    }
                }
            }
        }

        // SEKWAN ADMIN EXCLUSIVE: Pendaftaran Baru Approval Queue
        if (authState.currentUserRole == "Sekwan Admin") {
            item {
                Text(
                    text = "DRAF PERSETUJUAN PENDAFTARAN USER BARU",
                    fontWeight = FontWeight.Bold,
                    color = EmeraldPrimary,
                    fontSize = 12.sp,
                    letterSpacing = 0.5.sp
                )
            }

            if (pendingBySekwan.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = "Tidak ada permohonan pendaftaran baru yang tertunda.",
                            fontSize = 12.sp,
                            modifier = Modifier.padding(16.dp),
                            textAlign = TextAlign.Center,
                            color = LightText
                        )
                    }
                }
            } else {
                items(pendingBySekwan) { user ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, AmberGold.copy(alpha = 0.3f), RoundedCornerShape(12.dp)),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(user.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Badge(containerColor = AmberGold, contentColor = Color.Black) {
                                    Text(user.role, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Email: ${user.email}", fontSize = 12.sp, color = LightText)
                            Text("No Anggota/NIP: ${user.nipOrId}", fontSize = 12.sp, color = LightText)
                            Text("Faksi/Bagian: ${user.factionOrDivision}", fontSize = 12.sp, color = LightText)

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { viewModel.approveRegistration(user.id) },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(Icons.Default.Check, contentDescription = "Accept", modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Setujui", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }

                                OutlinedButton(
                                    onClick = { viewModel.rejectRegistration(user.id) },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "Reject", modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Tolak", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        // GENERAL QUICK SUMMARY OF UPCOMING EVENTS
        item {
            Text(
                text = "INFORMASI TERKINI & PETUNJUK",
                fontWeight = FontWeight.Bold,
                color = EmeraldPrimary,
                fontSize = 12.sp
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Cara Mengkonfirmasi Kehadiran Rapat",
                        fontWeight = FontWeight.Bold,
                        color = AmberGold,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "1. Pilih Tab 'Undangan' di menu bawah.\n" +
                                "2. Klik pada surat undangan aktif dewan yang dikirimkan oleh Sekwan.\n" +
                                "3. Baca lampiran surat keputusan resmi.\n" +
                                "4. Isi konfirmasi (Hadir, Izin, Absen) dan keterangan lainnya jika berhalangan.\n" +
                                "5. Sekwan akan memantau rincian kehadiran Anda secara real-time.",
                        fontSize = 12.sp,
                        color = LightText,
                        lineHeight = 18.sp
                    )
                }
            }
        }
    }
}

@Composable
fun AgendaTab(viewModel: DesiViewModel) {
    val agendas by viewModel.allAgendas.collectAsStateWithLifecycle()
    val authState by viewModel.authState.collectAsStateWithLifecycle()
    var isAddingAgenda by remember { mutableStateOf(false) }

    val agendaForm by viewModel.agendaForm.collectAsStateWithLifecycle()

    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }

    if (isAddingAgenda) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Tambah Agenda Rapat", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = EmeraldPrimary)
                IconButton(onClick = { isAddingAgenda = false }) {
                    Icon(Icons.Default.Close, contentDescription = "Close")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Tema/Judul Agenda") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = desc,
                onValueChange = { desc = it },
                label = { Text("Deskripsi Pembahasan") },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 3
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = date,
                    onValueChange = { date = it },
                    label = { Text("Tanggal (YYYY-MM-DD)") },
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = time,
                    onValueChange = { time = it },
                    label = { Text("Waktu (HH:MM WIB)") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                label = { Text("Ruangan/Tempat Pelaksanaan") },
                modifier = Modifier.fillMaxWidth()
            )

            if (agendaForm.error != null) {
                Text(
                    text = agendaForm.error ?: "",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(vertical = 8.dp),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    viewModel.updateAgendaForm {
                        it.copy(
                            title = title,
                            description = desc,
                            date = date,
                            time = time,
                            location = location
                        )
                    }
                    viewModel.createAgenda()
                    // Reset fields
                    isAddingAgenda = false
                    title = ""
                    desc = ""
                    date = ""
                    time = ""
                    location = ""
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
            ) {
                Text("BAGIKAN AGENDA KERJA", fontWeight = FontWeight.Bold)
            }
        }
    } else {
        Scaffold(
            floatingActionButton = {
                if (authState.currentUserRole == "Sekwan Admin") {
                    FloatingActionButton(
                        onClick = { isAddingAgenda = true },
                        containerColor = EmeraldPrimary,
                        contentColor = Color.White
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Agenda Baru")
                    }
                }
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp)
            ) {
                Text(
                    text = "JADWAL AGENDA DPRD KOTA PRABUMULIH",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = EmeraldPrimary,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                if (agendas.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Belum ada agenda rapat kerja dewan terjadwal.", color = LightText, fontSize = 14.sp)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(agendas) { agenda ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(IntrinsicSize.Min)
                                ) {
                                    // Side vertical visual accent line
                                    Box(
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .width(6.dp)
                                            .background(AmberGold)
                                    )

                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Text(agenda.title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = EmeraldPrimary)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(agenda.description, fontSize = 13.sp, color = LightText)
                                        
                                        Spacer(modifier = Modifier.height(10.dp))
                                        
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.CalendarToday, contentDescription = "Date", modifier = Modifier.size(14.dp), tint = AmberGold)
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(agenda.date, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            }
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.AccessTime, contentDescription = "Time", modifier = Modifier.size(14.dp), tint = AmberGold)
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(agenda.time, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Default.Place, contentDescription = "Place", modifier = Modifier.size(14.dp), tint = AmberGold)
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(agenda.location, fontSize = 12.sp)
                                        }

                                        // Option for Sekwan Admin to delete agenda
                                        if (authState.currentUserRole == "Sekwan Admin") {
                                            Divider(modifier = Modifier.padding(vertical = 8.dp))
                                            Text(
                                                text = "Hapus Agenda",
                                                color = Color.Red,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier
                                                    .clickable { viewModel.deleteAgenda(agenda) }
                                                    .padding(4.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun UndanganTab(viewModel: DesiViewModel) {
    val invitations by viewModel.allInvitations.collectAsStateWithLifecycle()
    val authState by viewModel.authState.collectAsStateWithLifecycle()
    var isCreatingInvitation by remember { mutableStateOf(false) }

    val invitationForm by viewModel.invitationForm.collectAsStateWithLifecycle()

    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var geminiTopic by remember { mutableStateOf("") }

    if (isCreatingInvitation) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Buat Undangan Resmi", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = EmeraldPrimary)
                IconButton(onClick = { isCreatingInvitation = false }) {
                    Icon(Icons.Default.Close, contentDescription = "Close")
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // GOOGLE GEMINI DRAFT GENERATOR SECTION
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = EmeraldPrimary.copy(alpha = 0.08f)),
                border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.2f))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Draft Otomatis Resmi dengan Google Gemini AI:",
                        fontWeight = FontWeight.Bold,
                        color = EmeraldPrimary,
                        fontSize = 11.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Sebutkan topik rapat dewan, asisten AI akan menyusun kalimat formil ber-Kop Surat Pemkot Prabumulih automatically.",
                        fontSize = 11.sp,
                        color = LightText
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = geminiTopic,
                            onValueChange = { geminiTopic = it },
                            placeholder = { Text("Contoh: Rapat Evaluasi Dana Bos", fontSize = 12.sp) },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = { viewModel.draftInvitationWithGemini(geminiTopic) },
                            colors = ButtonDefaults.buttonColors(containerColor = AmberGold, contentColor = Color.Black),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            if (invitationForm.isGenerating) {
                                CircularProgressIndicator(color = EmeraldPrimary, modifier = Modifier.size(16.dp))
                            } else {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = "Generate", modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Draft", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Judul Surat Undangan") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = desc,
                onValueChange = { desc = it },
                label = { Text("Ringkasan / Agenda Singkat") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = date,
                    onValueChange = { date = it },
                    label = { Text("Tanggal") },
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = time,
                    onValueChange = { time = it },
                    label = { Text("Waktu") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                label = { Text("Lokasi") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text("Isi Dokumen Surat Resmi (Simpan untuk Anggota):", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = EmeraldPrimary)
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(
                value = invitationForm.documentContent,
                onValueChange = { viewModel.updateInvitationForm { f -> f.copy(documentContent = it) } },
                label = { Text("Lembaran Surat Resmi") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                maxLines = 15
            )

            if (invitationForm.error != null) {
                Text(
                    text = invitationForm.error ?: "",
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(vertical = 6.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    viewModel.updateInvitationForm {
                        it.copy(
                            title = title,
                            description = desc,
                            date = date,
                            time = time,
                            location = location
                        )
                    }
                    viewModel.createInvitation()
                    // Reset
                    isCreatingInvitation = false
                    title = ""
                    desc = ""
                    date = ""
                    time = ""
                    location = ""
                    geminiTopic = ""
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
            ) {
                Text("KIRIM UNDANGAN RESMI (DELEGASIKAN)", fontWeight = FontWeight.Bold)
            }
        }
    } else {
        Scaffold(
            floatingActionButton = {
                if (authState.currentUserRole == "Sekwan Admin") {
                    FloatingActionButton(
                        onClick = { isCreatingInvitation = true },
                        containerColor = EmeraldPrimary,
                        contentColor = Color.White
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Buat Undangan")
                    }
                }
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp)
            ) {
                Text(
                    text = "SURAT UNDANGAN DEWAN DPRD KOTA PRABUMULIH",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = EmeraldPrimary,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                if (invitations.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Belum ada surat undangan rapat dewan dikirimkan.", color = LightText, fontSize = 14.sp)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(invitations) { invitation ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.selectInvitation(invitation) },
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(invitation.title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = EmeraldPrimary)
                                        Icon(Icons.Default.ArrowForwardIos, contentDescription = "Detail", modifier = Modifier.size(16.dp), tint = AmberGold)
                                    }
                                    
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(invitation.description, fontSize = 13.sp, color = LightText)

                                    Divider(modifier = Modifier.padding(vertical = 10.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(20.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.CalendarMonth, contentDescription = "Date", modifier = Modifier.size(14.dp), tint = AmberGold)
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(invitation.date, fontSize = 12.sp)
                                        }

                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.LocationOn, contentDescription = "Location", modifier = Modifier.size(14.dp), tint = AmberGold)
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(invitation.location, fontSize = 12.sp)
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))
                                    
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(EmeraldPrimary.copy(alpha = 0.08f))
                                            .padding(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.AttachFile, contentDescription = "Doc", modifier = Modifier.size(14.dp), tint = EmeraldPrimary)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Lampiran: ${invitation.documentTitle}", fontWeight = FontWeight.Medium, fontSize = 11.sp, color = EmeraldPrimary)
                                    }

                                    if (authState.currentUserRole == "Sekwan Admin") {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = "Hapus Surat",
                                            color = Color.Red,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier
                                                .clickable { viewModel.deleteInvitation(invitation) }
                                                .padding(4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InvitationDetailScreen(viewModel: DesiViewModel) {
    val invitation by viewModel.selectedInvitation.collectAsStateWithLifecycle()
    val rsvpStatus by viewModel.selectedUserRsvp.collectAsStateWithLifecycle()
    val allRsvps by viewModel.selectedInvitationRsvps.collectAsStateWithLifecycle()
    val authState by viewModel.authState.collectAsStateWithLifecycle()

    var selectedRsvp by remember { mutableStateOf("Hadir") }
    var rsvpReason by remember { mutableStateOf("") }
    var showFullDocument by remember { mutableStateOf(false) }

    if (invitation == null) return

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Header navigation back
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.closeInvitationDetail() }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = EmeraldPrimary)
                }
                Text("Lembar Detail Surat Rapat", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = EmeraldPrimary)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Main Detail Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(invitation!!.title, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = EmeraldPrimary)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(invitation!!.description, fontSize = 14.sp, color = LightText)

                    Divider(modifier = Modifier.padding(vertical = 12.dp))

                    Text("Rincian Operasional:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = AmberGold)
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Row(modifier = Modifier.padding(vertical = 2.dp)) {
                        Text("• Tanggal: ", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(invitation!!.date, fontSize = 13.sp)
                    }
                    Row(modifier = Modifier.padding(vertical = 2.dp)) {
                        Text("• Waktu: ", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(invitation!!.time, fontSize = 13.sp)
                    }
                    Row(modifier = Modifier.padding(vertical = 2.dp)) {
                        Text("• Tempat: ", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(invitation!!.location, fontSize = 13.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // DOCUMENT ATTACHMENT ACTION CARD
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = EmeraldPrimary.copy(alpha = 0.08f)),
                border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.2f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Description, contentDescription = "Doc", tint = EmeraldPrimary, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(invitation!!.documentTitle, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = EmeraldPrimary)
                            Text("Draf Resmi Kesekretariatan • txt", fontSize = 11.sp, color = LightText)
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { showFullDocument = true },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.FileOpen, contentDescription = "Read", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Buka Dokumen Resmi", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // CLIENT EXCLUSIVE: RSVP RESPONSE PANEL
            if (authState.currentUserRole != "Sekwan Admin") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Konfirmasi Kehadiran Rapat (RSVP):", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = EmeraldPrimary)
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Hadir", "Izin", "Absen").forEach { option ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            if (selectedRsvp == option) EmeraldPrimary else EmeraldPrimary.copy(
                                                alpha = 0.08f
                                            )
                                        )
                                        .clickable { selectedRsvp = option }
                                        .padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = option,
                                        color = if (selectedRsvp == option) Color.White else EmeraldPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }

                        if (selectedRsvp != "Hadir") {
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedTextField(
                                value = rsvpReason,
                                onValueChange = { rsvpReason = it },
                                label = { Text("Ketik Alasan / Keterangan Berhalangan") },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = {
                                viewModel.submitRsvp(selectedRsvp, rsvpReason)
                                rsvpReason = ""
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                        ) {
                            Text("KIRIM KONFIRMASI", fontWeight = FontWeight.Bold)
                        }

                        if (rsvpStatus != null) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color.Green.copy(alpha = 0.1f))
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = "Sent", tint = Color(0xFF007E33), modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Terkirim: Anda mengkonfirmasi [${rsvpStatus!!.status}]",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF007E33)
                                )
                            }
                        }
                    }
                }
            } else {
                // ADMIN (SEKWAN) EXCLUSIVE: VIEW WORKPLACE RSVPs SUMMARY LIST
                Text(
                    text = "REKAPITULASI KEHADIRAN ANGGOTA & STAFF (RSVP):",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = EmeraldPrimary,
                    modifier = Modifier.padding(vertical = 8.dp)
                )

                if (allRsvps.isEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                    ) {
                        Text(
                            text = "Belum ada anggota atau staff dewan yang mengirim konfirmasi.",
                            fontSize = 12.sp,
                            color = LightText,
                            modifier = Modifier.padding(14.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            allRsvps.forEach { rsvp ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(rsvp.userName, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text(rsvp.userRole, fontSize = 11.sp, color = LightText)
                                        if (rsvp.reason.isNotEmpty()) {
                                            Text("Ket: ${rsvp.reason}", fontSize = 11.sp, color = Color.Red, style = MaterialTheme.typography.bodySmall)
                                        }
                                    }

                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(
                                                when (rsvp.status) {
                                                    "Hadir" -> Color.Green.copy(alpha = 0.15f)
                                                    "Izin" -> Color.Yellow.copy(alpha = 0.15f)
                                                    else -> Color.Red.copy(alpha = 0.15f)
                                                }
                                            )
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = rsvp.status,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            color = when (rsvp.status) {
                                                "Hadir" -> Color(0xFF007E33)
                                                "Izin" -> Color(0xFFB8860B)
                                                else -> Color.Red
                                            }
                                        )
                                    }
                                }
                                Divider(color = MaterialTheme.colorScheme.surfaceVariant)
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }

        // FULL DOCUMENT SCREEN OVERLAY SHEET
        if (showFullDocument) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.6f))
                    .clickable { showFullDocument = false },
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth(0.92f)
                        .fillMaxHeight(0.85f)
                        .clickable(enabled = false) {}, // prevent click-through
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.FilePresent, contentDescription = "Doc Icon", tint = EmeraldPrimary)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Lembaran Dokumen Resmi", fontWeight = FontWeight.Bold, color = EmeraldPrimary, fontSize = 15.sp)
                            }
                            IconButton(onClick = { showFullDocument = false }) {
                                Icon(Icons.Default.Close, contentDescription = "Close")
                            }
                        }

                        Divider(modifier = Modifier.padding(vertical = 8.dp))

                        // Scrollable Document Sheet
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .background(MintLight.copy(alpha = 0.3f))
                                .border(1.dp, Color.Gray.copy(alpha = 0.3f))
                                .padding(12.dp)
                        ) {
                            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                                Text(
                                    text = invitation!!.documentContent,
                                    fontSize = 12.sp,
                                    lineHeight = 18.sp,
                                    fontFamily = FontFamily.Monospace,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Button(
                            onClick = { showFullDocument = false },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                        ) {
                            Text("Tutup Dokumen", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ChatTab(viewModel: DesiViewModel) {
    val chatMode by viewModel.chatMode.collectAsStateWithLifecycle()
    val messages by viewModel.allChatMessages.collectAsStateWithLifecycle()
    val authState by viewModel.authState.collectAsStateWithLifecycle()

    var textTyped by remember { mutableStateOf("") }
    val focusManager = LocalFocusManager.current
    val listState = rememberLazyListState()

    // Filter messages based on chat mode (Group vs AI Assistant)
    val filteredMessages = remember(messages, chatMode) {
        messages.filter { msg ->
            if (chatMode == "AI") msg.isAiAssistant
            else !msg.isAiAssistant
        }
    }

    // Scroll chat to end when new messages arrive
    LaunchedEffect(filteredMessages.size) {
        if (filteredMessages.isNotEmpty()) {
            listState.animateScrollToItem(filteredMessages.size - 1)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Mode Selector: Group Chat vs AI Assistant
        TabRow(
            selectedTabIndex = if (chatMode == "GROUP") 0 else 1,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = EmeraldPrimary,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[if (chatMode == "GROUP") 0 else 1]),
                    color = AmberGold
                )
            }
        ) {
            Tab(
                selected = chatMode == "GROUP",
                onClick = { viewModel.setChatMode("GROUP") },
                text = { Text("Diskusi Humas DPRD", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                selectedContentColor = EmeraldPrimary,
                unselectedContentColor = LightText
            )
            Tab(
                selected = chatMode == "AI",
                onClick = { viewModel.setChatMode("AI") },
                text = { Text("Tanya DESI AI", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                selectedContentColor = EmeraldPrimary,
                unselectedContentColor = LightText
            )
        }

        // Info Tip
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(EmeraldDark.copy(alpha = 0.08f))
                .padding(vertical = 6.dp, horizontal = 16.dp)
        ) {
            Text(
                text = if (chatMode == "AI") {
                    "Sekretaris Interaktif Google Gemini siap menjawab tugas operasional dewan."
                } else {
                    "Chat internal dewan. Ketik '/ai [pertanyaan]' di sini jika ingin bertanya ke Gemini."
                },
                fontSize = 11.sp,
                color = EmeraldPrimary,
                fontWeight = FontWeight.Medium
            )
        }

        // List of Chats
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(SoftGray)
        ) {
            if (filteredMessages.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = if (chatMode == "AI") Icons.Default.SmartToy else Icons.Default.Sms,
                            contentDescription = "Empty",
                            tint = Color.LightGray,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (chatMode == "AI") {
                                "Kirim pesan pertama Anda untuk mulai mengobrol dengan DESI AI."
                            } else {
                                "Belum ada diskusi dewan. Mulai percakapan sekarang!"
                            },
                            color = LightText,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 24.dp)
                        )
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredMessages) { msg ->
                        val isMe = msg.senderId == authState.currentUserId
                        val isSystemAi = msg.senderId == 0

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = when {
                                isMe -> Arrangement.End
                                isSystemAi -> Arrangement.Start
                                else -> Arrangement.Start
                            }
                        ) {
                            Column(
                                modifier = Modifier.widthIn(max = 300.dp),
                                horizontalAlignment = when {
                                    isMe -> Alignment.End
                                    isSystemAi -> Alignment.Start
                                    else -> Alignment.Start
                                }
                            ) {
                                // Sender tag name
                                if (!isMe) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = msg.senderName,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            color = EmeraldPrimary
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(3.dp))
                                                .background(if (isSystemAi) AmberGold else EmeraldPrimary.copy(alpha = 0.1f))
                                                .padding(horizontal = 4.dp, vertical = 1.dp)
                                        ) {
                                            Text(
                                                text = msg.senderRole,
                                                fontSize = 8.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSystemAi) Color.Black else EmeraldPrimary
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                }

                                // Message bubble box
                                Box(
                                    modifier = Modifier
                                        .clip(
                                            RoundedCornerShape(
                                                topStart = 12.dp,
                                                topEnd = 12.dp,
                                                bottomStart = if (isMe || isSystemAi) 12.dp else 0.dp,
                                                bottomEnd = if (!isMe || isSystemAi) 12.dp else 0.dp
                                            )
                                        )
                                        .background(
                                            when {
                                                isMe -> EmeraldPrimary
                                                isSystemAi -> MintLight
                                                else -> Color.White
                                            }
                                        )
                                        .border(
                                            width = 1.dp,
                                            color = when {
                                                isMe -> EmeraldPrimary
                                                isSystemAi -> EmeraldPrimary.copy(alpha = 0.2f)
                                                else -> Color.LightGray.copy(alpha = 0.4f)
                                            },
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .padding(10.dp)
                                ) {
                                    Text(
                                        text = msg.message,
                                        color = when {
                                            isMe -> Color.White
                                            else -> DarkText
                                        },
                                        fontSize = 13.sp,
                                        lineHeight = 18.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Bottom Chat Input panel
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .navigationBarsPadding()
                .imePadding()
                .border(1.dp, Color.Gray.copy(alpha = 0.15f))
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = textTyped,
                onValueChange = { textTyped = it },
                placeholder = {
                    Text(
                        if (chatMode == "AI") "Ketik pertanyaan Anda ke DESI AI..."
                        else "Ketik obrolan humas dewan..."
                    )
                },
                modifier = Modifier.weight(1f),
                singleLine = false,
                maxLines = 4,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = EmeraldPrimary,
                    focusedLabelColor = EmeraldPrimary
                )
            )

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(
                onClick = {
                    if (textTyped.isNotBlank()) {
                        viewModel.sendChatMessage(textTyped)
                        textTyped = ""
                        focusManager.clearFocus()
                    }
                },
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(EmeraldPrimary)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Default.Send,
                    contentDescription = "Send",
                    tint = Color.White
                )
            }
        }
    }
}
