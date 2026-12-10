package graphics;

import org.joml.*;

import java.lang.Math;

public class Camera
{
	static float DEFAULT_YAW = 90.0f;
	static float DEFAULT_PITCH = 0.0f;
	static float DEFAULT_SPEED = 2.0f;
	static double DEFAULT_SENSITIVITY = 0.1;
	
	static Vector3f worldUp = new Vector3f(0.0f, 1.0f, 0.0f);
	
	public Vector3f position;
	Vector3f tempPosition;
	
	public Vector3f front;
	Vector3f up;
	Vector3f right;
	
	public float pitch, yaw, speed;
	public double sensitivity;
	
	Matrix4f view;
	
	public Camera(Vector3f position, float pitch, float yaw, float speed, double sensitvity)
	{
		this.position = position;
		this.pitch = pitch;
		this.yaw = yaw;
		this.speed = speed;
		this.sensitivity = sensitivity;
		
		front = new Vector3f(0.0f, 0.0f, -1.0f);
		up = new Vector3f(0.0f, 1.0f, 0.0f);
		right = new Vector3f(1.0f, 0.0f, 0.0f);
		view = new Matrix4f();
		tempPosition = new Vector3f();
		
		updateVectors();
	}
	
	public Camera(Vector3f position)
	{
		this(position, DEFAULT_PITCH, DEFAULT_YAW, DEFAULT_SPEED, DEFAULT_SENSITIVITY);
	}
	
	public Matrix4f viewMatrix()
	{
		updateVectors();
		
		tempPosition.x = position.x + front.x;
		tempPosition.y = position.y + front.y;
		tempPosition.z = position.z + front.z;
		
		view.identity();
		
		view.lookAt(position, tempPosition, up);
		
		updateVectors();
		
		return view;
	}
	
	public void addPitch(float delta)
	{
		pitch += delta;
		pitch = Math.min(Math.max(-90.0f, pitch), 90.0f);
		
		updateVectors();
	}
	
	public void setPitch(float pitch)
	{
		this.pitch = pitch;
		
		updateVectors();
	}
	
	public void addYaw(float delta)
	{
		yaw += delta;
		
		updateVectors();
	}
	
	public void setYaw(float yaw)
	{
		this.yaw = yaw;
		
		updateVectors();
	}
	
	public void forwardPitch(float speed)
	{
		position.add(front.mul(speed));
		front.div(speed);
	}
	
	public void forward(float speed)
	{
		position.x += Math.cos(Math.toRadians(yaw)) * speed;
		position.z += Math.sin(Math.toRadians(yaw)) * speed;
	}
	
	public void strafe(float speed)
	{
		position.add(right.mul(speed));
		right.div(speed);
	}
	
	public void up(float speed)
	{
		position.y += speed;
	}
	
	private void updateVectors()
	{
		front.x = (float) (Math.cos(Math.toRadians(yaw)) * Math.cos(Math.toRadians(pitch)));
		front.y = (float) Math.sin(Math.toRadians(pitch));
		front.z = (float) (Math.sin(Math.toRadians(yaw)) * Math.cos(Math.toRadians(pitch)));
		front.normalize();
		
		right.x = front.x;
		right.y = front.y;
		right.z = front.z;
		right.cross(worldUp).normalize();
		
		up.x = right.x;
		up.y = right.y;
		up.z = right.z;
		up.cross(front).normalize();
	}
}