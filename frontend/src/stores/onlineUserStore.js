import { ref } from "vue";
import { defineStore } from "pinia";
import apiClient from "../api/apiClient.js";

export const onlineUserStore = defineStore(
    'onlineUser',
    () => {
        const onlineUserCount = ref(0);
        const activeSessionCount = ref(0);
        const loggedInSessionCount = ref(0);
        const guestSessionCount = ref(0);
        let updateInterval = null;

        // 获取在线用户数据
        async function fetchOnlineUsers() {
            try {
                const response = await apiClient.get('/online-users');
                onlineUserCount.value = response.onlineUserCount || 0;
                activeSessionCount.value = response.activeSessionCount || 0;
                loggedInSessionCount.value = response.loggedInSessionCount || 0;
                guestSessionCount.value = response.guestSessionCount || 0;
                console.log('Session stats:', {
                    onlineUsers: onlineUserCount.value,
                    activeSessions: activeSessionCount.value,
                    loggedInSessions: loggedInSessionCount.value,
                    guestSessions: guestSessionCount.value
                });
            } catch (error) {
                console.error('获取在线用户数据失败:', error);
            }
        }

        // 定时更新获取在线用户数据
        function startUpdateInterval() {
            if (updateInterval) {
                clearInterval(updateInterval);
            }
            updateInterval = setInterval(() => {
                fetchOnlineUsers();
            }, 60000);
        }

        // 停止定时更新
        function stopUpdateInterval() {
            if (updateInterval) {
                clearInterval(updateInterval);
                updateInterval = null;
            }
        }

        // 手动更新一次
        async function updateOnce() {
            await fetchOnlineUsers();
        }

        return {
            onlineUserCount,
            activeSessionCount,
            loggedInSessionCount,
            guestSessionCount,
            fetchOnlineUsers,
            startUpdateInterval,
            stopUpdateInterval,
            updateOnce
        };
    }
);