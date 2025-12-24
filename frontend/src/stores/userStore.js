import {ref, computed} from "vue";
import {defineStore} from "pinia";

export const userStore = defineStore(
    'user', () => {
        const user = ref(JSON.parse(localStorage.getItem('user')) || null)
        const isLogin = computed(() => !!user.value)
        const loginTime = ref(user.value?.loginTime || null)

        function setUser(userData) {
            user.value = userData
        }

        return {
            currentUser:user,
            isLogin,
            setUser
        }
    }
)