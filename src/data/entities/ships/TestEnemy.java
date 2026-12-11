package data.entities.ships;

import org.joml.*;

import graphics.models.*;

import game.*;
import game.two.*;
import game.three.*;

import static game.Game.*;

public class TestEnemy extends Ship {
	
	public TestEnemy(Vector3f initPos) {
		
		super(null, null, null, null, 100);
		
		Vector2f pos2d = new Vector2f(pos.x, pos.z);
		entity2d = new Entity2D(pos2d, new Hitbox2D(pos2d, 0.0f, 10.0f, 10.0f));
		entity3d = new Entity3D(pos, new Hitbox3D(pos, rot, 10.0f, 10.0f, 10.0f));
		
		model = decoder().importModel("chihirofujisaki/chihirofujisaki.rsr");
		
		path = new EnemyPath();
		
		this.pos = initPos;
		
		model.setAnimation(new EnemyAnimation(this.pos));
		
	}
	
	@Override
	public void updateLogic(double dt) {}
	
	private class EnemyPath extends Path {
		
		@Override
		public void getTime(Vector3f pos, Vector3f rot, double dt) {
			float yPos = (float) (100 / (getT() * 16));
			pos.set((float) getT(), yPos, yPos);
		}
		
	}
	
}

class EnemyAnimation extends Animation {
	
	Vector3f pos;
	
	public EnemyAnimation(Vector3f pos) {
		super(null, Double.MAX_VALUE);
		this.pos = pos;
	}
	
	@Override
	public Matrix4f getTransform(String name) {
		
		if (name.equals("body"))
			return new Matrix4f().translate(pos).scale(0.025f, 0.025f, 0.025f);
		
		return new Matrix4f();
		
	}
	
}