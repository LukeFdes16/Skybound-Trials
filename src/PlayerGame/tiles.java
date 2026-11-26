package PlayerGame;

public class tiles {
	public class TileMap {

	    // Tile map for the level
	    static int[][] map = {
	        {1,1,1,1,1,1,1,1,1,1,1,1,1,1,1},
	        {1,0,0,0,0,0,0,0,0,0,0,0,0,0,1},
	        {1,0,2,2,0,0,3,0,0,4,4,0,0,0,1},
	        {1,0,0,0,0,0,3,0,0,0,0,0,5,0,1},
	        {1,0,0,1,1,0,3,0,1,1,0,0,0,0,1},
	        {1,0,0,0,0,0,0,0,0,0,0,0,0,0,1},
	        {1,0,4,4,0,0,2,2,0,0,3,3,0,0,1},
	        {1,0,0,0,0,0,0,0,0,0,0,0,0,0,1},
	        {1,0,0,5,0,0,0,4,4,0,0,0,2,0,1},
	        {1,1,1,1,1,1,1,1,1,1,1,1,1,1,1}
	    };

	    public static void main(String[] args) {

	        // Print tile map to console
	        for (int row = 0; row < map.length; row++) {
	            for (int col = 0; col < map[row].length; col++) {
	                System.out.print(map[row][col] + " ");
	            }
	            System.out.println();
	        }
	    }
	}

}
