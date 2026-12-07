package es.comanda.app.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val light=lightColorScheme(primary=Color(0xFF171717),onPrimary=Color.White,background=Color(0xFFF0F0F2),onBackground=Color(0xFF171717),surface=Color.White,onSurface=Color(0xFF171717),surfaceVariant=Color(0xFFE7E7EA),onSurfaceVariant=Color(0xFF666666),outline=Color(0xFFDADADD),secondaryContainer=Color(0xFFE5E5E8),onSecondaryContainer=Color(0xFF171717),error=Color(0xFFB3261E))
private val dark=darkColorScheme(primary=Color(0xFFF5F5F5),onPrimary=Color(0xFF171717),background=Color(0xFF101012),onBackground=Color(0xFFF5F5F5),surface=Color(0xFF1C1C1F),onSurface=Color(0xFFF5F5F5),surfaceVariant=Color(0xFF27272B),onSurfaceVariant=Color(0xFFA5A5AA),outline=Color(0xFF343438),secondaryContainer=Color(0xFF343438),onSecondaryContainer=Color(0xFFF5F5F5),error=Color(0xFFFFB4AB))
private fun type(size:Int,weight:FontWeight=FontWeight.Normal)=TextStyle(fontFamily=FontFamily.SansSerif,fontSize=size.sp,fontWeight=weight,lineHeight=(size+5).sp,fontFeatureSettings="tnum")
@Composable fun ComandaTheme(isDark:Boolean,content:@Composable ()->Unit){MaterialTheme(colorScheme=if(isDark)dark else light,typography=Typography(displaySmall=type(36,FontWeight.Bold),headlineLarge=type(30,FontWeight.Bold),headlineMedium=type(26,FontWeight.SemiBold),titleLarge=type(22,FontWeight.SemiBold),titleMedium=type(17,FontWeight.Medium),bodyLarge=type(16),bodyMedium=type(14),bodySmall=type(12),labelLarge=type(14,FontWeight.SemiBold),labelMedium=type(12,FontWeight.Medium)),shapes=Shapes(small=RoundedCornerShape(12.dp),medium=RoundedCornerShape(18.dp),large=RoundedCornerShape(24.dp),extraLarge=RoundedCornerShape(32.dp)),content=content)}
