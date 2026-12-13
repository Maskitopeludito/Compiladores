.data

.text
call main
li a7, 10
ecall

main:
addi sp, sp, -160
sw ra, 156(sp)
li a0, 0
sw a0, 0(sp)
li a0, 1
sw a0, 4(sp)
li a0, 0
sw a0, 12(sp)
while_start_0:
lw a0, 12(sp)
sw a0, 16(sp)
li a0, 10
mv t1, a0
lw t0, 16(sp)
slt a0, t0, t1
beqz a0, while_end_1
lw a0, 0(sp)
li a7, 1
ecall
li a0, 10
li a7, 11
ecall
lw a0, 0(sp)
sw a0, 16(sp)
lw a0, 4(sp)
mv t1, a0
lw t0, 16(sp)
add a0, t0, t1
sw a0, 8(sp)
lw a0, 4(sp)
sw a0, 0(sp)
lw a0, 8(sp)
sw a0, 4(sp)
lw a0, 12(sp)
sw a0, 16(sp)
li a0, 1
mv t1, a0
lw t0, 16(sp)
add a0, t0, t1
sw a0, 12(sp)
j while_start_0
while_end_1:
main_end_2:
lw ra, 156(sp)
addi sp, sp, 160
ret
