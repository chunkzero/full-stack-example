package com.chunkzero.example.golf

import com.chunkzero.chunk.runtime.Component
import com.chunkzero.example.world.Marks

@Component(Component.Scope.PROCESS)
fun oakmere(): Course = Course.from(Marks.read("oakmere"))
