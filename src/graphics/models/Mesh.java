package graphics.models;

import static org.lwjgl.opengl.GL30.*;

public class Mesh
{
	final int vbo, vao, elements;
	
	public Mesh(float[] vertices, int[] indices)
	{
		this.elements = indices.length;
		
		vbo = glGenBuffers();
		vao = glGenVertexArrays();
		glBindVertexArray(vao);
		
		glBindBuffer(GL_ARRAY_BUFFER, vbo);
		glBufferData(GL_ARRAY_BUFFER, vertices, GL_STATIC_DRAW);
		
		glVertexAttribPointer(0, 3, GL_FLOAT, false, Float.BYTES * 8, 0);
		glEnableVertexAttribArray(0);
		
		glVertexAttribPointer(1, 3, GL_FLOAT, true, Float.BYTES * 8, Float.BYTES * 3);
		glEnableVertexAttribArray(1);
		
		glVertexAttribPointer(2, 2, GL_FLOAT, false, Float.BYTES * 8, Float.BYTES * 6);
		glEnableVertexAttribArray(2);
		
		glBindVertexArray(0);
		glBindBuffer(GL_ARRAY_BUFFER, 0);
	}
	
	public int getVBO()
	{
		return vbo;
	}
	
	public int getVAO()
	{
		return vao;
	}
	
	public int elements()
	{
		return elements;
	}
}