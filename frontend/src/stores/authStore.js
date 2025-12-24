import {ref} from "vue";
import {computed} from "vue";
import {AuthAPI} from "../api/auth.js";
import {defineStore} from "pinia";
import {userStore} from "./userStore.js";
import {notificationStore} from "./notificationStore.js";
import {router} from "../router";
import {getDeviceInfo} from "../util/deviceInfo.js";

export const authStore = defineStore(
    'auth', () => {
        async function login(credential) {
            try {
                const response = await AuthAPI.login(credential)
                console.log(response)
                const useUserStore = userStore()
                useUserStore.setUser(response)
                localStorage.setItem('user', JSON.stringify(response))

                const useNotificationStore = notificationStore()
                useNotificationStore.addNotification({
                    message: 'Login successful',
                    type: 'success',
                })
                await router.push('/')
            } catch (error) {
                console.log(error)
                const useNotificationStore = notificationStore()
                useNotificationStore.addNotification({
                    message: error.message || 'Login failed',
                    type: 'error',
                })
            }
        }

        async function logout(user) {
            try {
                const browserInfo = await getDeviceInfo.getBrowserVersion()
                console.log(browserInfo)
                const response =await AuthAPI.logout({
                    username: user.username,
                    browserInfo: browserInfo
                })
                console.log(response)
                const useUserStore = userStore()
                useUserStore.setUser(null)
                localStorage.removeItem('user')
                localStorage.removeItem('cart')
                localStorage.removeItem('products')

                const useNotificationStore = notificationStore()
                useNotificationStore.addNotification({
                    message: response.message,
                    type: 'success',
                })
                await router.push('/')
            } catch (error) {
                console.log(error)
                const useNotificationStore = notificationStore()
                useNotificationStore.addNotification({
                    message: error.message || 'Logout failed',
                    type: 'error',
                })
            }
        }

        return{
            login,
            logout
        }
    }
)
