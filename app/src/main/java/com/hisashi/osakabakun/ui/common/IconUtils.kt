package com.hisashi.osakabakun.ui.common

import com.hisashi.osakabakun.R
import com.hisashi.osakabakun.model.AlcoholType

fun getAlcoholIcon(type: AlcoholType): Int {
    return when (type) {

        AlcoholType.BEER ->
            R.drawable.beer_icon

        AlcoholType.SAKE ->
            R.drawable.sake_icon

        AlcoholType.WHISKY ->
            R.drawable.whisky_icon

        AlcoholType.WINE ->
            R.drawable.wine_icon

        AlcoholType.SHOCHU ->
            R.drawable.shochu_icon

        AlcoholType.OTHER ->
            R.drawable.other_icon
    }
}