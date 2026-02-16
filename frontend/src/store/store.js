import { configureStore } from '@reduxjs/toolkit'
import authReducer from './authSlice'
import shipmentReducer from './shipmentSlice'
import alertReducer from './alertSlice'

export const store = configureStore({
    reducer: {
        auth: authReducer,
        shipments: shipmentReducer,
        alerts: alertReducer,
    },
})
