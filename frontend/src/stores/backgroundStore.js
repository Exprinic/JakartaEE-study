import {defineStore} from "pinia";
import {ref} from "vue";

export const backgroundStore = defineStore('background',() => {
    const isOverlayActive = ref(false)
    function setActive() {
        isOverlayActive.value = !isOverlayActive.value
    }

    return {
        isOverlayActive,
        setActive,
    }
})
