export const getDeviceInfo = {
    getBrowserVersion: async () => {
        const browserName = navigator.userAgent.match(/(Firefox|MSIE|Trident.*rv[ :]|Opera|Version.*?Android|Chrome|Safari)/)[0]
        const browserVersion = navigator.userAgent.match(/(Firefox|MSIE|Trident.*rv[ :]|Opera|Version.*?Android|Chrome|Safari)\/([0-9.]+)/)[0]
        return `${browserName} ${browserVersion}`
    }
}
