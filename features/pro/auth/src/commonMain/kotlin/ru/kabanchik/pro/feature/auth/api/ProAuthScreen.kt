package ru.kabanchik.pro.feature.auth.api

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import kabanchik.features.pro.auth.generated.resources.Res
import kabanchik.features.pro.auth.generated.resources.app_icon_pro
import org.jetbrains.compose.resources.painterResource
import ru.kabanchik.common.feature.auth.api.CommonAuthContent
import ru.kabanchik.common.scaffold.toolbar.CommonToolbarModel
import ru.kabanchik.common.screenSize.PartFillingScreen
import ru.kabanchik.common.tools.textResource.TextResource
import ru.kabanchik.common.uiKit.widgets.toolbar.AffectScaffold

@Composable
fun ProAuthScreen(component: ProAuthComponent) {
    val state by component.uiState.collectAsState()

    AffectScaffold(toolbar = CommonToolbarModel.Title(TextResource.Raw("")))

    PartFillingScreen {
        CommonAuthContent(
            login = state.login,
            password = state.password,
            isLoading = state.isLoading,
            isAuthorizing = true,
            isRegistrationAvailable = false,
            imagePainter = painterResource(Res.drawable.app_icon_pro),
            onAuthorizeClicked = component::onAuthorizeClicked,
            onLoginChange = component::onLoginChanged,
            onPasswordChange = component::onPasswordChanged,
            isPasswordVisible = state.isPasswordVisible,
            onChangePasswordVisibility = component::onChangePasswordVisibility,
        )
    }
}
