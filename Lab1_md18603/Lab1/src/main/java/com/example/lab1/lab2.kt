package com.example.lab1
fun main (){
    // lam viec voi null safety
    /*val  tenSV : String? = "ho tan huy"
    if (tenSV!=null) {
        val masv = getThongTinSV(tenSV!!)
        println("ma so sinh vien $tenSV: $masv")
    }*/
    val sv1: SinhVien = SinhVien("ho tan huy", "PH11331", 9.5f)
    val sv2: SinhVien = SinhVien("ho huu nhat", "PH113332", 8.5f)

    sv2.daTotNghiep=false
    sv2.tuoi=20


    val sv3: SinhVien= SinhVien( tenSV= "ho tan huyyyy", mssv= "PH11335", diemTb= 9.5f, daTotnghiep=false, tuoi=24   )
    println(sv1.getThongTin())
    println(sv2.getThongTin())
   println(sv3.getThongTin())


}
/*fun getThongTinSV ( tenSV: String) : String ? {
    when (tenSV){
        "ho tan huy" ->{
            return "PH11331"
        }
        "ho huu nhat" -> return "PH113332"
    }
    return null


}*/