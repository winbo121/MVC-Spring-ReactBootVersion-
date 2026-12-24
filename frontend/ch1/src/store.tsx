import { configureStore } from "@reduxjs/toolkit";
import loginSlice from './slices/loginSlice'



const store = configureStore({
    reducer:{
        "loginSlice": loginSlice.reducer
    }
})

export type AppDispath = typeof store.dispatch

export type RootState = ReturnType<typeof store.getState>

export default store
