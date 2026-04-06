package com.example.lab1
fun main (){
    println(" hello")
    println(" hihihaha")
    // khai bao va su dung bien
    var a: Int=1
    a=2
    val b: Int=2
    var c=a+b
    val m : String ="Tong 2 so $a va $b la: $c"
    println (m)

    val soA=1
    val soB=0f
    val kq=phepChia (soA, soB)
    println ( kq)
    // khai bao va sử dụng mảng
    val arrX = intArrayOf(1,2,3,4)
    var arrY = arrayOf(1.3f, "A",1)
     println ("""Gia tri dau tien trong mang x: ${arrX[0]} | gia tri thu hai trong mang Y: ${arrY[1]}""".trimMargin())

}
fun phepChia( soA:Int, soB:Float) :String{
    if (soB==0f){
        return "soB khong duoc bang 0!"

    }
    val thuong= soA/soB
    return "Thuong cua $soA va $soB la: $thuong"
}
class lab1 {
}