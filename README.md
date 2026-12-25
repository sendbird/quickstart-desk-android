# Sendbird Desk for Android sample
![Platform](https://img.shields.io/badge/platform-ANDROID-orange.svg)
![Languages](https://img.shields.io/badge/language-JAVA-orange.svg)

## Introduction

Built with Sendbird Chat platform, Sendbird Desk is a live chat customer support that offers customer satisfaction through enhanced engagement. Through its integration, Desk SDK for Android enables you to easily customize your ticketing support system with a UI theme, thereby elevating your overall customers’ experience. For example, you can modify the inbox - a management tool and storage unit for the agents’ and tickets’ conversations - to fit within your color scheme and layout.

### More about Sendbird Desk for Android

Find out more about Sendbird Desk for Android on [Desk for Android doc](https://sendbird.com/docs/desk/sdk/v1/android/quickstart/create-first-ticket). If you need any help in resolving any issues or have questions, visit [our community](https://community.sendbird.com).

<br />

## Before getting started

This section shows you the prerequisites you need for testing Sendbird Desk for Android sample app.

### Requirements

- Android 5.0 (API level 21) or higher
- Use the Desk SDK dependency declared in [app/build.gradle](app/build.gradle).

### Try the sample app using your data 

To use your own application, replace `APP_ID` in [MyApplication.java](app/src/main/java/com/sendbird/desk/android/sample/app/MyApplication.java) with your test application ID and rebuild the sample.

> Note: After creating the Sendbird application, please be sure to contact [sales](https://get.sendbird.com/talk-to-sales.html) to enable the **Desk** menu onto the dashboard. Currently, Sendbird Desk is available only for **free-trial** or **Enterprise** plans.

Following the previous instructions will allow you to experience the sample app with your data from the Sendbird application.

**Keep sign-in without a token off.** This is the default (**Settings > Application > Security > Access token permission > Deny login**). The sample signs in with a user ID and an access token. With the default sample app ID, you can leave the access token empty. Create test users with an access token in a test application:

- **With the dashboard**: open your test application in the [Sendbird Dashboard](https://dashboard.sendbird.com), go to **Users**, create a user, and issue an access token for the user.
- **With the [Sendbird CLI](https://tools.docs.sendbird.com/readme/quickstart)** 0.7.0 or later: sign in, and then find the ID of your organization and of your test application. The email address of your Sendbird account must be verified. The CLI requires Node.js 22.23.4+ (22.x) or 24.22.1+ (24.x).

```bash
npm install -g @sendbird/cli@latest

sendbird login
sendbird org list
sendbird app list
```

Replace `YOUR_ORG_ID` and `YOUR_APP_ID`. Run this command only if `sample-alice` does not exist. For an existing user, use the saved token or issue a new one in the dashboard. Use a new output filename each time. Make sure that `YOUR_APP_ID` is the ID of a test application, not a production application. The command saves the response, which contains the `access_token` of the new user, to a file. Delete the file when you no longer need it:

```bash
sendbird chat user create --org-id YOUR_ORG_ID --app-id YOUR_APP_ID --user-id sample-alice --nickname Alice --issue-access-token true --secret-output ~/sendbird-test-user.json --yes
```

Enter **User ID** (for example, `sample-alice`), **Access Token**, and **User Name** (for example, `Alice`). The user ID can be a non-email ID. Tap **Connect**. After both Chat and Desk authenticate, the sample saves the token for automatic sign-in. Tap **Disconnect** to clear it.

The sample stores the access token in app-private preferences for convenience. **In production, obtain user tokens from your server**, which issues them through the Platform API. Follow your app’s secure storage policy and renew expired tokens through your server. Never embed a Platform API token in the app.

> **Note**: Before you launch your app, make sure that **Access token permission** is **Deny login**, and [authenticate users with a token](https://sendbird.com/docs/security/documentation/app/user-authentication).

<br />

### Troubleshooting

- **Sign-in fails.** Check that the user belongs to the application you selected. Copy only the value of `access_token` from that user’s file, without the quotes. If the token was revoked, enter a new one.
- **The CLI cannot save the token.** Choose a new file path for `--secret-output` in a private directory outside the repository. If the user already exists, use the saved token or issue a new one in the dashboard.
- **Desk is unavailable.** Confirm that Desk is enabled for the same test application in the Sendbird Dashboard.

## Install the Desk SDK in your own project

The sample already includes the required Gradle configuration. To use the same setup in your own project, add the Sendbird repository to the existing `dependencyResolutionManagement` block in [settings.gradle](settings.gradle).

```gradle
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven { url "https://repo.sendbird.com/public/maven" }
    }
}
```

Add the Desk dependency to the app module’s [build.gradle](app/build.gradle), then sync Gradle.

```gradle
dependencies {
    implementation 'com.sendbird.sdk:sendbird-desk-android-sdk:1.1.7'
}
```

## For further reference

Please visit the following link to learn more about Desk SDK for Android: https://github.com/sendbird/SendBird-Desk-SDK-Android
