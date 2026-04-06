package com.example.lab1

class SinhVien ( val tenSV: String, var mssv: String, var diemTb: Float ){
    var daTotNghiep : Boolean?= null
    var tuoi : Int?= null
     constructor( tenSV: String, mssv: String, diemTb: Float, daTotnghiep: Boolean , tuoi: Int) : this(tenSV, mssv, diemTb) {
         this.daTotNghiep = daTotnghiep
         this.tuoi = tuoi
     }
    fun getThongTin (): String{
        var thongtin: String
        if (daTotNghiep!=null && tuoi!=null) {
            thongtin = "Ten:$tenSV, mssv:$mssv, DiemTB:$diemTb, datotnghiep:$daTotNghiep, tuoi:$tuoi"
        }
        else {
            thongtin = "Ten:$tenSV, mssv:$mssv, DiemTB:$diemTb"
        }
        return thongtin
    }
    }
