.data

.text
call main
li a7, 10
ecall

main:
addi sp, sp, -160
sw ra, 156(sp)
li a0, 2
sw a0, 8(sp)
li a0, 3
sw a0, 12(sp)
li a0, 4
mv t1, a0
lw t0, 12(sp)
mul a0, t0, t1
mv t1, a0
lw t0, 8(sp)
add a0, t0, t1
sw a0, 0(sp)
lw a0, 0(sp)
li a7, 1
ecall
li a0, 10
li a7, 11
ecall
li a0, 2
sw a0, 8(sp)
li a0, 3
mv t1, a0
lw t0, 8(sp)
add a0, t0, t1
sw a0, 8(sp)
li a0, 4
mv t1, a0
lw t0, 8(sp)
mul a0, t0, t1
sw a0, 4(sp)
lw a0, 4(sp)
li a7, 1
ecall
li a0, 10
li a7, 11
ecall
li a0, 20
sw a0, 8(sp)
li a0, 5
mv t1, a0
lw t0, 8(sp)
sub a0, t0, t1
sw a0, 8(sp)
li a0, 3
mv t1, a0
lw t0, 8(sp)
sub a0, t0, t1
li a7, 1
ecall
li a0, 10
li a7, 11
ecall
li a0, 100
sw a0, 8(sp)
li a0, 10
mv t1, a0
lw t0, 8(sp)
div a0, t0, t1
sw a0, 8(sp)
li a0, 5
mv t1, a0
lw t0, 8(sp)
div a0, t0, t1
li a7, 1
ecall
li a0, 10
li a7, 11
ecall
lw a0, 0(sp)
sw a0, 8(sp)
lw a0, 4(sp)
mv t1, a0
lw t0, 8(sp)
mul a0, t0, t1
sw a0, 8(sp)
li a0, 7
mv t1, a0
lw t0, 8(sp)
div a0, t0, t1
sw a0, 8(sp)
li a0, 1
mv t1, a0
lw t0, 8(sp)
add a0, t0, t1
li a7, 1
ecall
li a0, 10
li a7, 11
ecall
li a0, 7
sw a0, 4(sp)
sw a0, 0(sp)
lw a0, 0(sp)
sw a0, 8(sp)
lw a0, 4(sp)
mv t1, a0
lw t0, 8(sp)
add a0, t0, t1
li a7, 1
ecall
li a0, 10
li a7, 11
ecall
main_end_0:
lw ra, 156(sp)
addi sp, sp, 160
ret
